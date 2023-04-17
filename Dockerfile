# Runtime image shared by every backend service.
# Build the jars first, then: docker build --build-arg SERVICE=orders .
FROM eclipse-temurin:17-jre

ARG SERVICE
WORKDIR /app
COPY ${SERVICE}/target/${SERVICE}.jar /app/app.jar

EXPOSE 8080
ENV SERVER_PORT=8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
