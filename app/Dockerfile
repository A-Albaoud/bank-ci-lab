# The jar is built by Maven first (mvn package), then copied in here.
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/bank-app.jar bank-app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "bank-app.jar"]
