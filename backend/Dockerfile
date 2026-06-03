FROM eclipse-temurin:17-jdk
ARG JAR_FILE=target/backend-0.0.1-SNAPSHOT.jar
WORKDIR /app
COPY target/*.jar app.jar
ENTRYPOINT ["java","-jar","/app/app.jar"]
