FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

COPY target/transaction-1.0.0-prod.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]