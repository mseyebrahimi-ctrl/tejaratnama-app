import os, sys
sys.path.insert(0, os.path.dirname(os.path.dirname(__file__)))
from fastapi.testclient import TestClient
from app.main import app

client = TestClient(app)


def _auth_headers():
    tok = client.post("/api/auth/login", json={"email": "admin@tejaratnama.com", "password": "admin123"}).json()["access_token"]
    return {"Authorization": f"Bearer {tok}"}

def _create_deal():
    r = client.post("/api/deals", json={"title": "معامله تست", "goods": "خشکبار", "amount": 1000, "currency": "Toman"}, headers=_auth_headers())
    assert r.status_code == 200
    return r.json()


def test_create_deal():
    d = _create_deal()
    assert d["id"] > 0
    assert d["stage"] == "agreement"
    assert d["status"] == "active"


def test_register_guarantee_both_sides():
    d = _create_deal()
    did = d["id"]
    r1 = client.post(f"/api/deals/{did}/guarantees", json={"party_role": "buyer", "guarantee_type": "deposit", "amount": 500}, headers=_auth_headers())
    assert r1.status_code == 200
    r2 = client.post(f"/api/deals/{did}/guarantees", json={"party_role": "seller", "guarantee_type": "check", "amount": 500}, headers=_auth_headers())
    assert r2.status_code == 200
    gs = client.get(f"/api/deals/{did}/guarantees").json()
    assert len(gs) == 2
    roles = {g["party_role"] for g in gs}
    assert roles == {"buyer", "seller"}


def test_one_party_cannot_release_guarantee():
    d = _create_deal()
    did = d["id"]
    g = client.post(f"/api/deals/{did}/guarantees", json={"party_role": "buyer", "guarantee_type": "deposit", "amount": 100}, headers=_auth_headers()).json()
    # register seller guarantee too so stage can progress
    client.post(f"/api/deals/{did}/guarantees", json={"party_role": "seller", "guarantee_type": "deposit", "amount": 100}, headers=_auth_headers())
    # contract draft + approvals
    client.post(f"/api/deals/{did}/contract", json={"guarantee_amount": 100}, headers=_auth_headers())
    client.post(f"/api/deals/{did}/contract/approve", params={"party": "buyer"}, headers=_auth_headers())
    client.post(f"/api/deals/{did}/contract/approve", params={"party": "seller"}, headers=_auth_headers())
    # progress to release stage
    client.post(f"/api/deals/{did}/stage", json={"stage": "guarantee"}, headers=_auth_headers())
    client.post(f"/api/deals/{did}/stage", json={"stage": "shipping"}, headers=_auth_headers())
    client.post(f"/api/deals/{did}/stage", json={"stage": "inspection"}, headers=_auth_headers())
    client.post(f"/api/deals/{did}/stage", json={"stage": "release"}, headers=_auth_headers())
    import time as _t
    # a non-admin (buyer-role) user cannot release even if requested_by says inspector
    _email = f"buyer{_t.time()}@t.com"
    client.post("/api/auth/register", json={"email": _email, "password": "pass123"})
    _tok = client.post("/api/auth/login", json={"email": _email, "password": "pass123"}).json()["access_token"]
    _uh = {"Authorization": f"Bearer {_tok}"}
    r = client.post(f"/api/deals/{did}/guarantees/{g['id']}/release", json={"requested_by": "inspector"}, headers=_uh)
    assert r.status_code == 403
    r2 = client.post(f"/api/deals/{did}/guarantees/{g['id']}/release", json={"requested_by": "admin"}, headers=_uh)
    assert r2.status_code == 403
    # admin (inspector-capable) can release
    r3 = client.post(f"/api/deals/{did}/guarantees/{g['id']}/release", json={"requested_by": "inspector"}, headers=_auth_headers())
    assert r3.status_code == 200
    assert r3.json()["lock_status"] == "released"


def test_change_stage_requires_guarantees_and_approval():
    d = _create_deal()
    did = d["id"]
    # cannot jump to guarantee without contract approval
    r = client.post(f"/api/deals/{did}/stage", json={"stage": "guarantee"}, headers=_auth_headers())
    assert r.status_code == 400
    # register both guarantees
    client.post(f"/api/deals/{did}/guarantees", json={"party_role": "buyer", "guarantee_type": "deposit", "amount": 10}, headers=_auth_headers())
    client.post(f"/api/deals/{did}/guarantees", json={"party_role": "seller", "guarantee_type": "deposit", "amount": 10}, headers=_auth_headers())
    # contract + approvals
    client.post(f"/api/deals/{did}/contract", json={"guarantee_amount": 10}, headers=_auth_headers())
    client.post(f"/api/deals/{did}/contract/approve", params={"party": "buyer"}, headers=_auth_headers())
    client.post(f"/api/deals/{did}/contract/approve", params={"party": "seller"}, headers=_auth_headers())
    # now stage change works
    r2 = client.post(f"/api/deals/{did}/stage", json={"stage": "guarantee"}, headers=_auth_headers())
    assert r2.status_code == 200
    assert r2.json()["stage"] == "guarantee"
    # cannot go backwards
    r3 = client.post(f"/api/deals/{did}/stage", json={"stage": "agreement"}, headers=_auth_headers())
    assert r3.status_code == 400


def test_inspector_receipt_and_arbitration():
    d = _create_deal()
    did = d["id"]
    r = client.post(f"/api/deals/{did}/inspector/receipt", json={"tracking_code": "TRK-123", "receipt": "رسید ناظر"})
    # requires admin auth -> should be 401 without token
    assert r.status_code in (401, 403)
    # login admin
    tok = client.post("/api/auth/login", json={"email": "admin@tejaratnama.com", "password": "admin123"}).json()["access_token"]
    headers = {"Authorization": f"Bearer {tok}"}
    r2 = client.post(f"/api/deals/{did}/inspector/receipt", json={"tracking_code": "TRK-123", "receipt": "رسید ناظر"}, headers=headers)
    assert r2.status_code == 200
    assert r2.json()["tracking_code"] == "TRK-123"
    r3 = client.post(f"/api/deals/{did}/inspector/refer-arbitration", headers=headers)
    assert r3.status_code == 200
    assert r3.json()["status"] == "disputed"
