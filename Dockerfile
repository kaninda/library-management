# Alpine : un Linux minimal, donc moins de failles possibles
FROM eclipse-temurin:25-jre-alpine

# Installe les correctifs de sécurité sortis depuis la création de l'image de base
RUN apk upgrade --no-cache

WORKDIR /app
COPY infrastructure/target/infrastructure-*.jar app.jar

# L'application ne tourne pas en root
USER 10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
