FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY target/*.jar app.jar
EXPOSE 8085
ENTRYPOINT ["java", "-Xms64m", "-Xmx256m", "-Dspring.data.mongodb.uri=mongodb://mongodb:27017/newsdb", "-jar", "app.jar"]
