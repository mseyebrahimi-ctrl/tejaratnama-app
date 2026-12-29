from datetime import datetime, timedelta
from jose import JWTError, jwt
from passlib.context import CryptContext
from fastapi import Depends, HTTPException, status
from fastapi.security import OAuth2PasswordBearer, HTTPBearer, HTTPAuthorizationCredentials
from sqlalchemy.orm import Session
from .database import get_db
from .models import User
import os
import sys

_DEFAULT_SECRET = "change-me-in-production-tejaratnama"
SECRET_KEY = os.getenv("SECRET_KEY", _DEFAULT_SECRET)
# Reject the default/weak secret in every environment (including dev).
# Allow test runners (pytest) to import the module with an ephemeral secret.
if SECRET_KEY == _DEFAULT_SECRET or not SECRET_KEY:
    if "pytest" in sys.modules or os.getenv("TESTING") == "1":
        SECRET_KEY = "test-only-secret-not-for-production-use"
    else:
        raise RuntimeError("SECRET_KEY must be set to a strong value (not the default)")
ALGORITHM = "HS256"

# Valid role values (server-side allow-list)
VALID_ROLES = {
    "user", "admin", "store",
    "company_ir", "company_tr", "buyer", "seller",
    "org_admin", "org_doc_expert", "org_commercial", "org_legal",
    "org_finance", "org_customs", "org_decision_maker",
}

# Refuse to start in production with the default weak secret.
if os.getenv("ENVIRONMENT", "").lower() in ("production", "prod") and SECRET_KEY == "change-me-in-production-tejaratnama":
    raise RuntimeError("SECRET_KEY must be set in production")
ACCESS_TOKEN_EXPIRE_MINUTES = 60 * 24 * 7

pwd_context = CryptContext(schemes=["bcrypt"], deprecated="auto")
oauth2_scheme = OAuth2PasswordBearer(tokenUrl="/api/auth/login")

def hash_password(p: str) -> str:
    return pwd_context.hash(p)

def verify_password(plain: str, hashed: str) -> bool:
    return pwd_context.verify(plain, hashed)

def create_access_token(data: dict, expires_delta: timedelta | None = None):
    to_encode = data.copy()
    expire = datetime.utcnow() + (expires_delta or timedelta(minutes=ACCESS_TOKEN_EXPIRE_MINUTES))
    to_encode.update({"exp": expire})
    return jwt.encode(to_encode, SECRET_KEY, algorithm=ALGORITHM)

optional_bearer = HTTPBearer(auto_error=False)

def get_current_user_optional(creds: HTTPAuthorizationCredentials | None = Depends(optional_bearer), db: Session = Depends(get_db)) -> User | None:
    if creds is None:
        return None
    try:
        return get_current_user(creds.credentials, db)
    except Exception:
        return None

def get_current_user(token: str = Depends(oauth2_scheme), db: Session = Depends(get_db)) -> User:
    cred_exc = HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="Invalid credentials")
    try:
        payload = jwt.decode(token, SECRET_KEY, algorithms=[ALGORITHM])
        sub = payload.get("sub")
        if sub is None:
            raise cred_exc
    except JWTError:
        raise cred_exc
    user = db.query(User).filter(User.id == int(sub)).first()
    if user is None or not user.is_active:
        raise cred_exc
    return user

def require_admin(user: User = Depends(get_current_user)) -> User:
    if user.role != "admin":
        raise HTTPException(status_code=403, detail="Admin only")
    return user


def require_roles(*roles):
    allowed = set(roles)
    def _dep(user: User = Depends(get_current_user)) -> User:
        if user.role not in allowed:
            raise HTTPException(status_code=403, detail="Forbidden")
        return user
    return _dep
