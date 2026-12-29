from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session
from ..database import get_db
from ..models import SubscriptionPlan, User
from ..schemas import SubscriptionPlanCreate, SubscriptionPlanOut
from ..auth import get_current_user, require_admin

router = APIRouter(prefix="/api/subscriptions", tags=["subscriptions"])

@router.get("/plans", response_model=list[SubscriptionPlanOut])
def list_plans(db: Session = Depends(get_db)):
    return db.query(SubscriptionPlan).filter(SubscriptionPlan.is_active == True).all()

@router.post("/plans", response_model=SubscriptionPlanOut)
def create_plan(data: SubscriptionPlanCreate, db: Session = Depends(get_db), admin=Depends(require_admin)):
    p = SubscriptionPlan(**data.model_dump())
    db.add(p); db.commit(); db.refresh(p)
    return p

@router.put("/plans/{pid}", response_model=SubscriptionPlanOut)
def update_plan(pid: int, data: SubscriptionPlanCreate, db: Session = Depends(get_db), admin=Depends(require_admin)):
    p = db.query(SubscriptionPlan).filter(SubscriptionPlan.id == pid).first()
    if not p: raise HTTPException(404, "Not found")
    for k,v in data.model_dump().items():
        setattr(p, k, v)
    db.commit(); db.refresh(p)
    return p

@router.post("/upgrade")
def upgrade(email: str, db: Session = Depends(get_db), admin=Depends(require_admin)):
    # Premium is granted only by an admin after payment verification (no free self-upgrade).
    user = db.query(User).filter(User.email == email).first()
    if not user:
        raise HTTPException(404, "User not found")
    user.subscription_level = "premium"
    db.commit()
    return {"ok": True, "email": user.email, "level": user.subscription_level}
