from fastapi import APIRouter, Depends, HTTPException, Query
from sqlalchemy.orm import Session
from datetime import datetime
from ..database import get_db
from ..models import Deal, Guarantee
from ..schemas import (DealCreate, DealOut, GuaranteeCreate, GuaranteeOut, ContractDraft,
                       StageChange, InspectorReceipt, GuaranteeReleaseRequest)
from ..auth import get_current_user, require_admin, get_current_user_optional

router = APIRouter(prefix="/api", tags=["deals"])

STAGES = ["agreement", "guarantee", "shipping", "inspection", "release"]
STAGE_LABELS = {
    "agreement": "توافق اولیه",
    "guarantee": "ثبت تضمین‌ها",
    "shipping": "ارسال و ترخیص",
    "inspection": "بازرسی و انطباق",
    "release": "آزادسازی و تسویه",
}


def _get_deal(db, did):
    d = db.query(Deal).filter(Deal.id == did).first()
    if not d:
        raise HTTPException(404, "Deal not found")
    return d


@router.get("/deals/stages")
def deal_stages():
    return [{"key": k, "label": v} for k, v in zip(STAGES, [STAGE_LABELS[s] for s in STAGES])]


@router.get("/deals", response_model=list[DealOut])
def list_deals(status: str = Query(None), stage: str = Query(None), db: Session = Depends(get_db), current=Depends(get_current_user_optional)):
    q = db.query(Deal)
    if status:
        q = q.filter(Deal.status == status)
    if stage:
        q = q.filter(Deal.stage == stage)
    # IDOR protection: anonymous sees demo deals only; authenticated non-admin sees demo + own
    if current is None:
        q = q.filter(Deal.is_demo == True)
    elif current.role != "admin":
        q = q.filter((Deal.is_demo == True) | (Deal.owner_user_id == current.id))
    return q.order_by(Deal.created_at.desc()).all()


@router.post("/deals", response_model=DealOut)
def create_deal(data: DealCreate, db: Session = Depends(get_db), current=Depends(get_current_user)):
    payload = data.model_dump()
    if current is not None:
        payload["owner_user_id"] = current.id
        if "is_demo" not in payload or payload.get("is_demo") is None:
            payload["is_demo"] = False
    d = Deal(**payload)
    db.add(d); db.commit(); db.refresh(d)
    return d


@router.get("/deals/{did}", response_model=DealOut)
def get_deal(did: int, db: Session = Depends(get_db), current=Depends(get_current_user_optional)):
    d = _get_deal(db, did)
    if not d.is_demo and current is None:
        raise HTTPException(401, "Authentication required")
    if not d.is_demo and current is not None and current.role != "admin" and d.owner_user_id not in (None, current.id):
        raise HTTPException(403, "Forbidden")
    return d


@router.get("/deals/{did}/guarantees", response_model=list[GuaranteeOut])
def list_guarantees(did: int, db: Session = Depends(get_db), current=Depends(get_current_user_optional)):
    deal = _get_deal(db, did)
    if not deal.is_demo and current is None:
        raise HTTPException(401, "Authentication required")
    if not deal.is_demo and current is not None and current.role != "admin" and deal.owner_user_id not in (None, current.id):
        raise HTTPException(403, "Forbidden")
    return db.query(Guarantee).filter(Guarantee.deal_id == did).all()


@router.post("/deals/{did}/guarantees", response_model=GuaranteeOut)
def register_guarantee(did: int, data: GuaranteeCreate, db: Session = Depends(get_db), current=Depends(get_current_user)):
    deal = _get_deal(db, did)
    if not deal.is_demo and current.role != "admin" and deal.owner_user_id not in (None, current.id):
        raise HTTPException(403, "Forbidden")
    if data.party_role not in ("buyer", "seller"):
        raise HTTPException(400, "party_role must be buyer or seller")
    if data.guarantee_type not in ("check", "deposit"):
        raise HTTPException(400, "guarantee_type must be check or deposit")
    g = Guarantee(deal_id=did, **data.model_dump())
    db.add(g); db.commit(); db.refresh(g)
    return g


@router.post("/deals/{did}/contract", response_model=DealOut)
def set_contract_draft(did: int, data: ContractDraft, db: Session = Depends(get_db), current=Depends(get_current_user)):
    deal = _get_deal(db, did)
    if not deal.is_demo and current.role != "admin" and deal.owner_user_id not in (None, current.id):
        raise HTTPException(403, "Forbidden")
    deal.guarantee_amount = data.guarantee_amount
    deal.release_at = data.release_at
    deal.delay_penalty = data.delay_penalty
    deal.updated_at = datetime.utcnow()
    db.commit(); db.refresh(deal)
    return deal


@router.post("/deals/{did}/contract/approve")
def approve_contract(did: int, party: str = Query(...), db: Session = Depends(get_db), current=Depends(get_current_user)):
    deal = _get_deal(db, did)
    if not deal.is_demo and current.role != "admin" and deal.owner_user_id not in (None, current.id):
        raise HTTPException(403, "Forbidden")
    if party not in ("buyer", "seller"):
        raise HTTPException(400, "party must be buyer or seller")
    if party == "buyer":
        deal.buyer_approved = True
    else:
        deal.seller_approved = True
    db.commit(); db.refresh(deal)
    return {"deal_id": deal.id, "buyer_approved": deal.buyer_approved, "seller_approved": deal.seller_approved}


@router.post("/deals/{did}/stage", response_model=DealOut)
def change_stage(did: int, data: StageChange, db: Session = Depends(get_db), current=Depends(get_current_user)):
    deal = _get_deal(db, did)
    if not deal.is_demo and current.role != "admin" and deal.owner_user_id not in (None, current.id):
        raise HTTPException(403, "Forbidden")
    if data.stage not in STAGES:
        raise HTTPException(400, "invalid stage")
    # enforce forward progression
    cur_idx = STAGES.index(deal.stage)
    new_idx = STAGES.index(data.stage)
    if new_idx < cur_idx:
        raise HTTPException(400, "cannot move to previous stage")
    # guarantee stage requires both guarantees registered
    if data.stage in ("shipping", "inspection", "release"):
        gs = db.query(Guarantee).filter(Guarantee.deal_id == did).all()
        roles = {g.party_role for g in gs}
        if not ({"buyer", "seller"} <= roles):
            raise HTTPException(400, "both parties must register guarantees first")
    # contract must be approved by both before guarantee stage
    if data.stage != "agreement" and not (deal.buyer_approved and deal.seller_approved):
        raise HTTPException(400, "both parties must approve contract first")
    deal.stage = data.stage
    if data.stage == "release":
        deal.status = "completed"
    deal.updated_at = datetime.utcnow()
    db.commit(); db.refresh(deal)
    return deal


@router.post("/deals/{did}/inspector/approve-docs")
def inspector_approve_docs(did: int, db: Session = Depends(get_db), admin=Depends(require_admin)):
    deal = _get_deal(db, did)
    deal.status = deal.status or "active"
    db.commit()
    return {"deal_id": deal.id, "approved": True}


@router.post("/deals/{did}/inspector/receipt", response_model=DealOut)
def inspector_receipt(did: int, data: InspectorReceipt, db: Session = Depends(get_db), admin=Depends(require_admin)):
    deal = _get_deal(db, did)
    deal.tracking_code = data.tracking_code
    deal.inspector_receipt = data.receipt
    # propagate to guarantees
    for g in db.query(Guarantee).filter(Guarantee.deal_id == did).all():
        g.tracking_code = data.tracking_code
        g.inspector_receipt = data.receipt
    db.commit(); db.refresh(deal)
    return deal


@router.post("/deals/{did}/inspector/refer-arbitration")
def refer_arbitration(did: int, db: Session = Depends(get_db), admin=Depends(require_admin)):
    deal = _get_deal(db, did)
    deal.status = "disputed"
    db.commit()
    return {"deal_id": deal.id, "status": "disputed", "referred": True}


@router.post("/deals/{did}/guarantees/{gid}/release")
def release_guarantee(did: int, gid: int, data: GuaranteeReleaseRequest, db: Session = Depends(get_db), current=Depends(get_current_user)):
    deal = _get_deal(db, did)
    g = db.query(Guarantee).filter(Guarantee.id == gid, Guarantee.deal_id == did).first()
    if not g:
        raise HTTPException(404, "Guarantee not found")
    # Role is taken from the authenticated user (server-side), never from request body.
    if current.role not in ("inspector", "admin"):
        raise HTTPException(403, "A single party cannot release a guarantee alone")
    if deal.stage != "release":
        raise HTTPException(400, "Deal must be in release stage")
    g.lock_status = "released"
    g.status = "released"
    g.release_time = datetime.utcnow()
    db.commit(); db.refresh(g)
    return {"guarantee_id": g.id, "lock_status": g.lock_status, "released": True}
