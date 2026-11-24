# Runtime image shared by every backend service.
# Build the jars first (make build), then: docker build --build-arg SERVICE=orders .
FROM eclipse-temurin:21.0.13.1_2-jre-noble

ARG SERVICE
RUN test -n "$SERVICE" \
    && groupadd --system acme \
    && useradd --system --gid acme --no-create-home acme

WORKDIR /app
COPY docker/healthcheck.sh /usr/local/bin/healthcheck
COPY ${SERVICE}/target/${SERVICE}.jar /app/app.jar

USER acme
ENV SERVER_PORT=8080
EXPOSE 8080
HEALTHCHECK --interval=10s --timeout=3s --start-period=60s --retries=6 CMD ["healthcheck"]
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]
