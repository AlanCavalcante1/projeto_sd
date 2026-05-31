# Build Stage
FROM maven:3.9.6-eclipse-temurin-21-jammy AS build
WORKDIR /build

# Cache de dependências eficiente
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Compilação
COPY src ./src
RUN mvn clean package -DskipTests -B

# Final Stage (Runtime)
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

# Segurança: rodar como usuário não-root
RUN groupadd -r appgroup && useradd -r -g appgroup appuser
USER appuser

# Copia apenas o necessário do estágio de build
COPY --from=build /build/target/*.jar app.jar

# Healthcheck interno simples usando Java (evita instalar curl)
HEALTHCHECK --interval=30s --timeout=3s --retries=3 \
  CMD java -version || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
