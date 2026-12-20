FROM eclipse-temurin:25-jre
WORKDIR /app
COPY infrastructure/target/infrastructure-*.jar app.jar
USER 10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
