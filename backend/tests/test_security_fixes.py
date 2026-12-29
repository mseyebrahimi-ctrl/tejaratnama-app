import os, sys, time
os.environ.setdefault("FRONTEND_DIR", os.path.join(os.path.dirname(os.path.dirname(os.path.dirname(__file__))), "frontend", "out"))
sys.path.insert(0, os.path.dirname(os.path.dirname(__file__)))
from fastapi.testclient import TestClient
from app.main import app

client = TestClient(app)

def _admin():
    return client.post("/api/auth/login", json={"email": "admin@tejaratnama.com", "password": "admin123"}).json()["access_token"]

def _user():
    email = f"sec{int(time.time()*1000)}@t.com"
    client.post("/api/auth/register", json={"email": email, "password": "pass123"})
    return client.post("/api/auth/login", json={"email": email, "password": "pass123"}).json()["access_token"], email

def test_f6_upgrade_requires_admin():
    tok, email = _user()
    # non-admin cannot upgrade anyone
    r = client.post("/api/subscriptions/upgrade", params={"email": email}, headers={"Authorization": f"Bearer {tok}"})
    assert r.status_code in (401, 403)
    # admin can grant premium
    atok = _admin()
    r2 = client.post("/api/subscriptions/upgrade", params={"email": email}, headers={"Authorization": f"Bearer {atok}"})
    assert r2.status_code == 200
    assert r2.json()["level"] == "premium"

def test_f7_release_uses_server_role():
    atok = _admin()
    ah = {"Authorization": f"Bearer {atok}"}
    d = client.post("/api/deals", json={"title": "sec deal"}, headers=ah).json()
    did = d["id"]
    g = client.post(f"/api/deals/{did}/guarantees", json={"party_role": "buyer", "guarantee_type": "deposit", "amount": 10}, headers=ah).json()
    client.post(f"/api/deals/{did}/guarantees", json={"party_role": "seller", "guarantee_type": "deposit", "amount": 10}, headers=ah)
    client.post(f"/api/deals/{did}/contract", json={"guarantee_amount": 10}, headers=ah)
    client.post(f"/api/deals/{did}/contract/approve", params={"party": "buyer"}, headers=ah)
    client.post(f"/api/deals/{did}/contract/approve", params={"party": "seller"}, headers=ah)
    for s in ("guarantee", "shipping", "inspection", "release"):
        client.post(f"/api/deals/{did}/stage", json={"stage": s}, headers=ah)
    # non-admin spoofing requested_by cannot release
    utok, _ = _user()
    uh = {"Authorization": f"Bearer {utok}"}
    r = client.post(f"/api/deals/{did}/guarantees/{g['id']}/release", json={"requested_by": "admin"}, headers=uh)
    assert r.status_code == 403
    # admin can release
    r2 = client.post(f"/api/deals/{did}/guarantees/{g['id']}/release", json={"requested_by": "buyer"}, headers=ah)
    assert r2.status_code == 200

def test_f8_f12_auth_and_ownership():
    atok = _admin()
    ah = {"Authorization": f"Bearer {atok}"}
    d = client.post("/api/deals", json={"title": "owner deal", "is_demo": False}, headers=ah).json()
    did = d["id"]
    # unauthenticated
    assert client.get(f"/api/deals/{did}/guarantees").status_code in (401, 403)  # list now requires auth for non-demo? demo? deal is non-demo owned
    # Actually list allows? deal non-demo -> 401 for anonymous
    # different user cannot mutate
    utok, _ = _user()
    uh = {"Authorization": f"Bearer {utok}"}
    r = client.post(f"/api/deals/{did}/guarantees", json={"party_role": "buyer", "guarantee_type": "deposit", "amount": 1}, headers=uh)
    assert r.status_code == 403
    r = client.post(f"/api/deals/{did}/contract", json={"guarantee_amount": 1}, headers=uh)
    assert r.status_code == 403
    r = client.post(f"/api/deals/{did}/contract/approve", params={"party": "buyer"}, headers=uh)
    assert r.status_code == 403
    r = client.post(f"/api/deals/{did}/stage", json={"stage": "guarantee"}, headers=uh)
    assert r.status_code == 403

def test_f3_rate_limit_login():
    from app.routers import auth as A
    A._rate_buckets.clear()
    ip = "1.2.3.4"
    for _ in range(5):
        A._check_rate(ip, "login", limit=5, window=60)
    import pytest
    with pytest.raises(Exception):
        A._check_rate(ip, "login", limit=5, window=60)

def test_f4_rate_limit_register():
    from app.routers import auth as A
    A._rate_buckets.clear()
    ip = "5.6.7.8"
    for _ in range(5):
        A._check_rate(ip, "register", limit=5, window=60)
    import pytest
    with pytest.raises(Exception):
        A._check_rate(ip, "register", limit=5, window=60)

def test_f19_secret_key_not_default():
    from app import auth
    assert auth.SECRET_KEY != "change-me-in-production-tejaratnama"
    assert len(auth.SECRET_KEY) >= 16

def test_f2_cors_restricted():
    r = client.options("/api/health", headers={"Origin": "http://localhost:3000", "Access-Control-Request-Method": "POST"})
    # allow_methods should not be *
    assert "*" not in r.headers.get("access-control-allow-methods", "*")
    assert "POST" in r.headers.get("access-control-allow-methods", "")
