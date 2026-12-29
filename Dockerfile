# Stufe 1: bauen und testen. Schlägt ein Test fehl, entsteht kein Image.
FROM eclipse-temurin:21-jdk AS build
WORKDIR /projekt
COPY gradlew settings.gradle build.gradle ./
COPY gradle gradle
# Windows-Zeilenenden würden das Startskript unter Linux unbrauchbar machen
RUN sed -i 's/\r$//' gradlew && chmod +x gradlew
COPY src src
RUN --mount=type=cache,target=/root/.gradle ./gradlew build --no-daemon

# Stufe 2: nur Laufzeit, ohne Quellcode und Werkzeuge
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --no-create-home bahnkarte
COPY --from=build /projekt/build/libs/bahnkarte.jar bahnkarte.jar
USER bahnkarte
EXPOSE 8080
# Ohne curl, weil es im Basis-Image nicht garantiert ist
HEALTHCHECK --interval=10s --timeout=3s --start-period=60s --retries=5 \
    CMD ["bash", "-c", "exec 3<>/dev/tcp/127.0.0.1/8080 && printf 'GET /actuator/health/readiness HTTP/1.0\\r\\nHost: localhost\\r\\n\\r\\n' >&3 && grep -q UP <&3"]
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "bahnkarte.jar"]
