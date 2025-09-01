# ===== STAGE 1: BUILD =====
FROM maven:3.9-eclipse-temurin-21 AS builder
WORKDIR /workspace

# Cache inteligente de dependências
COPY pom.xml .
RUN mvn -q -e -DskipTests dependency:go-offline

# Copia o código e empacota
COPY src ./src
RUN mvn -q -DskipTests package

# ===== STAGE 2: RUNTIME (JRE) =====
FROM eclipse-temurin:21-jre
# Timezone e flags de memória otimizadas para container
ENV TZ=America/Sao_Paulo \
    JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75.0 -XX:InitialRAMPercentage=25.0 -XX:+HeapDumpOnOutOfMemoryError -XX:+ExitOnOutOfMemoryError"

# Usuário não-root
RUN addgroup --system app && adduser --system --ingroup app app
USER app
WORKDIR /app

# Copia o JAR gerado (ajuste o nome se quiser fixar)
# Se o seu jar final tem um nome estável, por exemplo geo-organizador-1.0.0.jar, pode copiar direto.
COPY --chown=app:app --from=builder /workspace/target/*.jar /app/app.jar

# Porta padrão do Spring Boot
EXPOSE 8080

# Healthcheck simples (opcional): verifica /actuator/health se você tiver actuator
# HEALTHCHECK --interval=30s --timeout=3s --start-period=30s --retries=3 CMD wget -qO- http://localhost:8080/actuator/health | grep UP || exit 1

ENTRYPOINT ["java","-jar","/app/app.jar"]
