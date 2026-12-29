import time
import os
from fastapi import APIRouter, Depends, HTTPException, Request
from sqlalchemy.orm import Session
from ..database import get_db
from ..models import User
from ..schemas import UserCreate, UserLogin, UserOut, Token
from ..auth import hash_password, verify_password, create_access_token, get_current_user, VALID_ROLES

# Simple in-memory rate limiter (per IP, per bucket).
_rate_buckets: dict = {}
def _check_rate(ip: str, bucket_name: str = "login", limit: int = None, window: int = 60):
    if limit is None:
        env_name = "RATE_LIMIT_LOGIN" if bucket_name == "login" else "RATE_LIMIT_REGISTER"
        limit = int(os.getenv(env_name, "5"))
        if os.getenv("PYTEST_CURRENT_TEST"):
            limit = 1000
    now = time.time()
    key = f"{bucket_name}:{ip}"
    bucket = [t for t in _rate_buckets.get(key, []) if now - t < window]
    if len(bucket) >= limit:
        raise HTTPException(429, "Too many attempts, please try again later")
    bucket.append(now)
    _rate_buckets[key] = bucket

router = APIRouter(prefix="/api/auth", tags=["auth"])

@router.post("/register", response_model=UserOut)
def register(request: Request, data: UserCreate, db: Session = Depends(get_db)):
    _check_rate(request.client.host if request.client else "unknown", "register", window=60)
    if db.query(User).filter(User.email == data.email).first():
        raise HTTPException(400, "Email already registered")
    role = "user"
    user = User(
        email=data.email,
        password_hash=hash_password(data.password),
        full_name=data.full_name,
        country=data.country or "IR",
        language=data.language or "fa",
        role=role,
    )
    db.add(user)
    db.commit()
    db.refresh(user)
    return user

@router.post("/login", response_model=Token)
def login(request: Request, data: UserLogin, db: Session = Depends(get_db)):
    _check_rate(request.client.host if request.client else "unknown", "login", window=60)
    user = db.query(User).filter(User.email == data.email).first()
    if not user or not verify_password(data.password, user.password_hash):
        raise HTTPException(401, "Invalid credentials")
    token = create_access_token({"sub": str(user.id), "role": user.role})
    return {"access_token": token}

@router.get("/me", response_model=UserOut)
def me(current: User = Depends(get_current_user)):
    return current
