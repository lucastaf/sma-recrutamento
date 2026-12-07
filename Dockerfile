# ---- Build: backend (Maven) + frontend (o frontend-maven-plugin baixa o Node e compila o React para o jar)
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml .
COPY frontend/ frontend/
COPY src/ src/
RUN --mount=type=cache,target=/root/.m2 \
    --mount=type=cache,target=/root/.npm \
    --mount=type=cache,target=/build/frontend/node \
    mvn -q -B package -DskipTests

# ---- Runtime
FROM eclipse-temurin:17-jre
# Bibliotecas X11 para a GUI do JADE (usadas só com compose.gui.yaml)
RUN apt-get update \
    && apt-get install -y --no-install-recommends libxext6 libxrender1 libxtst6 libxi6 fontconfig \
    && rm -rf /var/lib/apt/lists/*
RUN useradd --system --create-home --home-dir /home/sma sma \
    && mkdir -p /app/data && chown sma:sma /app/data
WORKDIR /app
COPY --from=build /build/target/sma-recrutamento.jar /app/sma-recrutamento.jar
USER sma
ENV SMA_DATA_DIR=/app/data \
    SERVER_ADDRESS=0.0.0.0
EXPOSE 7070
ENTRYPOINT ["java", "-jar", "/app/sma-recrutamento.jar"]
