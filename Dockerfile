FROM python:3.11-slim

LABEL maintainer="Veronica Caledon <service@binx.ca>"
LABEL description="VCT floor finish coat count optimizer — burnishing response, repairability, and COF/slip compliance calculator"
LABEL org.opencontainers.image.title="vct-finish-layer-count-2026"
LABEL org.opencontainers.image.version="0.1.0"
LABEL org.opencontainers.image.url="https://www.binx.ca/floor-care.php"
LABEL org.opencontainers.image.source="https://github.com/VeronicaCaledon/vct-finish-layer-count-2026"
LABEL org.opencontainers.image.licenses="MIT"

WORKDIR /app

COPY engines/python/ engines/python/

RUN pip install --no-cache-dir -e engines/python/

ENTRYPOINT ["vct-assess"]
CMD ["--help"]
