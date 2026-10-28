# FE: static SPA (vanilla JS, no build step) served by nginx, which also proxies /api and legacy JSP screens to the BE
FROM nginx:1.27-alpine

ENV TZ=Asia/Seoul

COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY proxy_headers.inc /etc/nginx/conf.d/proxy_headers.inc
COPY public/ /usr/share/nginx/html/

# Third-party libraries are pinned and baked into the image so the running FE never depends on a CDN
ARG AG_GRID_VERSION=32.3.3
ARG APEXCHARTS_VERSION=3.54.1
ADD https://cdn.jsdelivr.net/npm/ag-grid-community@${AG_GRID_VERSION}/dist/ag-grid-community.min.js \
    https://cdn.jsdelivr.net/npm/ag-grid-community@${AG_GRID_VERSION}/styles/ag-grid.css \
    https://cdn.jsdelivr.net/npm/ag-grid-community@${AG_GRID_VERSION}/styles/ag-theme-quartz.css \
    /usr/share/nginx/html/static/vendor/ag-grid/
ADD https://cdn.jsdelivr.net/npm/apexcharts@${APEXCHARTS_VERSION}/dist/apexcharts.min.js \
    https://cdn.jsdelivr.net/npm/apexcharts@${APEXCHARTS_VERSION}/dist/apexcharts.css \
    /usr/share/nginx/html/static/vendor/apexcharts/
ARG THREE_VERSION=0.152.2
ADD https://cdn.jsdelivr.net/npm/three@${THREE_VERSION}/build/three.min.js /usr/share/nginx/html/static/vendor/three/
ARG WANGEDITOR_VERSION=5.1.23
ADD https://cdn.jsdelivr.net/npm/@wangeditor/editor@${WANGEDITOR_VERSION}/dist/index.js \
    https://cdn.jsdelivr.net/npm/@wangeditor/editor@${WANGEDITOR_VERSION}/dist/css/style.css \
    /usr/share/nginx/html/static/vendor/wangeditor/
ARG FULLCALENDAR_VERSION=6.1.15
ADD https://cdn.jsdelivr.net/npm/fullcalendar@${FULLCALENDAR_VERSION}/index.global.min.js /usr/share/nginx/html/static/vendor/fullcalendar/
RUN chmod -R a+rX /usr/share/nginx/html

EXPOSE 80
