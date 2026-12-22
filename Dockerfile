# Alpine : un Linux minimal, donc moins de failles possibles
FROM eclipse-temurin:25-jre-alpine

# Installe les correctifs de sécurité sortis depuis la création de l'image de base
RUN apk upgrade --no-cache

WORKDIR /app
COPY infrastructure/target/infrastructure-*.jar app.jar

# Agent App Insights : version figée, empreinte vérifiée (M7)
# Sans chaîne de connexion dans l'environnement, il reste inactif
ADD --chmod=644 --checksum=sha256:a9b07058abd6520b8a5c9d94602d9e8003212beb6bce99777780fa08a958097a \
  https://github.com/microsoft/ApplicationInsights-Java/releases/download/3.7.11/applicationinsights-agent-3.7.11.jar \
  applicationinsights-agent.jar

# L'application ne tourne pas en root
USER 10001
EXPOSE 8080
ENTRYPOINT ["java", "-javaagent:applicationinsights-agent.jar", "-jar", "app.jar"]
