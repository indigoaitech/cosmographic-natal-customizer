from __future__ import annotations

from fastapi import APIRouter, HTTPException
from fastapi.responses import Response

from app.ephemeris.calculator import (
    compute_natal_chart,
    compute_transit_chart,
    swe_version,
)
from app.geo.geocode import (
    GeocodeSearchResponse,
    geocode_or_http,
    geocode_search_or_http,
)
from app.geo.timezone import resolve_timezone
from app.models.schemas import (
    ChartPayload,
    GeocodeRequest,
    GeocodeResponse,
    HealthResponse,
    NatalChartRequest,
    TimezoneRequest,
    TimezoneResponse,
    TransitRequest,
)
from app.svg_renderer import NatalChartSVGRenderer

router = APIRouter(prefix="/v1")


@router.get("/health", response_model=HealthResponse, response_model_by_alias=True)
def health() -> HealthResponse:
    return HealthResponse(
        status="ok",
        service="cosmographic-ephemeris",
        swissEphemeris=swe_version(),
    )


@router.post("/geocode", response_model=GeocodeResponse, response_model_by_alias=True)
def geocode_endpoint(body: GeocodeRequest) -> GeocodeResponse:
    if not body.query and not (body.city and body.country):
        raise HTTPException(
            status_code=422,
            detail="Provide query, or both city and country.",
        )
    return geocode_or_http(city=body.city, country=body.country, query=body.query)


@router.post(
    "/geocode/search",
    response_model=GeocodeSearchResponse,
    response_model_by_alias=True,
)
def geocode_search_endpoint(body: GeocodeRequest) -> GeocodeSearchResponse:
    """Return multiple candidates so the UI can disambiguate birthplaces."""
    if not body.query and not (body.city and body.country):
        raise HTTPException(
            status_code=422,
            detail="Provide query, or both city and country.",
        )
    return geocode_search_or_http(
        city=body.city, country=body.country, query=body.query, limit=5
    )


@router.post("/timezone", response_model=TimezoneResponse, response_model_by_alias=True)
def timezone_endpoint(body: TimezoneRequest) -> TimezoneResponse:
    return resolve_timezone(body.lat, body.lon, body.local_datetime)


@router.post(
    "/natal-chart",
    response_model=ChartPayload,
    response_model_by_alias=True,
)
def natal_chart(body: NatalChartRequest) -> ChartPayload:
    return compute_natal_chart(body)


@router.post(
    "/sky",
    response_model=ChartPayload,
    response_model_by_alias=True,
)
def sky_chart(body: TransitRequest) -> ChartPayload:
    """Positions for a selected date/time (transit / sky-flow helper)."""
    return compute_transit_chart(body)


@router.post(
    "/natal-chart-svg",
    response_class=Response,
)
def natal_chart_svg(body: NatalChartRequest) -> Response:
    """Generate SVG natal chart visualization (print-ready)."""
    try:
        # Compute chart data
        chart = compute_natal_chart(body)
        
        # Render SVG
        renderer = NatalChartSVGRenderer()
        svg_string = renderer.generate(chart)
        
        # Return as SVG
        return Response(
            content=svg_string,
            media_type="image/svg+xml",
            headers={
                "Content-Disposition": "inline; filename=natal-chart.svg",
                "Cache-Control": "public, max-age=3600",
            }
        )
    except Exception as e:
        raise HTTPException(
            status_code=500,
            detail=f"SVG generation failed: {str(e)}"
        )
