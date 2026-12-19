FROM eclipse-temurin:21-jre
COPY goodskill-service/target/goodskill-service.jar /app/goodskill-service.jar
WORKDIR /app
CMD ["java", "-Dspring.profiles.active=docker", "-Duser.timezone=GMT+08", "-jar", "goodskill-service.jar"]
