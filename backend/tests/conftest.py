import os, sys
sys.path.insert(0, os.path.dirname(os.path.dirname(__file__)))
import pytest

@pytest.fixture(autouse=True)
def _reset_rate_buckets():
    try:
        from app.routers import auth as _auth
        _auth._rate_buckets.clear()
    except Exception:
        pass
    yield
