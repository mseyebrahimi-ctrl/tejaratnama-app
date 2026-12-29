from fastapi import FastAPI, Request
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import JSONResponse
from fastapi.staticfiles import StaticFiles
import os
from .database import Base, engine
from . import config as app_config
from . import models
from .routers import (auth, categories, brands, products, stores, price_sources,
                      prices, exchange_rates, compare, opportunities, favorites,
                      alerts, subscriptions, admin, merchants, deals, price_snapshots,
                      wizard, dashboard, chat, reviews, transit, companies, documents, org, cases)

Base.metadata.create_all(bind=engine)

# Lightweight migration: add new columns to existing tables (create_all does not alter)
def _migrate():
    from sqlalchemy import inspect, text
    insp = inspect(engine)
    def add_col(table, col, ddl):
        try:
            cols = [c["name"] for c in insp.get_columns(table)]
        except Exception:
            return
        if col in cols:
            return
        with engine.begin() as conn:
            try:
                conn.execute(text(f"ALTER TABLE {table} ADD COLUMN {col} {ddl}"))
            except Exception:
                pass
    add_col("price_alerts", "condition", "VARCHAR DEFAULT 'below'")
    add_col("merchant_profiles", "is_verified", "BOOLEAN DEFAULT FALSE")
    add_col("deals", "transit_route_id", "INTEGER")
    add_col("deals", "owner_user_id", "INTEGER")
    # ensure new tables exist (already via create_all)
_migrate()

app = FastAPI(title="TejaratNama API", version="1.0.0")

import os as _os
_allowed = _os.getenv("ALLOWED_ORIGINS", "http://localhost:3000,http://127.0.0.1:3000,https://tejaratnama-720d64d6.reverhost.com")
app.add_middleware(
    CORSMiddleware,
    allow_origins=[o.strip() for o in _allowed.split(",") if o.strip()],
    allow_credentials=True,
    allow_methods=["GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"],
    allow_headers=["Authorization", "Content-Type", "Accept", "X-Requested-With"],
)

@app.middleware("http")
async def org_section_gate(request: Request, call_next):
    # When the organization section is disabled, its pages return 404.
    if not app_config.org_enabled():
        path = request.url.path.rstrip("/") or "/"
        if path in ("/facilitation", "/secure-trade") or path.startswith("/org") or path.startswith("/api/org"):
            return JSONResponse({"detail": "Not Found"}, status_code=404)
    return await call_next(request)

@app.get("/api/config")
def app_config_endpoint():
    return {"org_enabled": bool(app_config.org_enabled())}

app.include_router(auth.router)
app.include_router(categories.router)
app.include_router(brands.router)
app.include_router(products.router)
app.include_router(stores.router)
app.include_router(price_sources.router)
app.include_router(prices.router)
app.include_router(exchange_rates.router)
app.include_router(compare.router)
app.include_router(opportunities.router)
app.include_router(favorites.router)
app.include_router(alerts.router)
app.include_router(subscriptions.router)
app.include_router(admin.router)
app.include_router(merchants.router)
app.include_router(deals.router)
app.include_router(price_snapshots.router)
app.include_router(wizard.router)
app.include_router(dashboard.router)
app.include_router(chat.router)
app.include_router(reviews.router)
app.include_router(transit.router)
app.include_router(companies.router)
app.include_router(documents.router)
app.include_router(org.router)
app.include_router(cases.router)

@app.get("/api/health")
def health():
    return {"status": "ok", "service": "TejaratNama"}

@app.on_event("startup")
def seed():
    from .seed import seed_data, seed_merchants, seed_price_snapshots, seed_transit_routes
    seed_data()
    seed_merchants()
    seed_price_snapshots()
    seed_transit_routes()

# Ensure seed runs even when startup events are not triggered (e.g. TestClient in newer Starlette)
seed()

# Serve frontend static export if present
_DEFAULT_FRONTEND = "/app/frontend/out"
if not os.path.isdir(_DEFAULT_FRONTEND):
    _candidate = os.path.join(os.path.dirname(os.path.dirname(os.path.dirname(__file__))), "frontend", "out")
    if os.path.isdir(_candidate):
        _DEFAULT_FRONTEND = _candidate
FRONTEND_DIR = os.environ.get("FRONTEND_DIR", _DEFAULT_FRONTEND)
if os.path.isdir(FRONTEND_DIR):
    app.mount("/", StaticFiles(directory=FRONTEND_DIR, html=True), name="frontend")
