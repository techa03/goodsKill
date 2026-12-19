FROM eclipse-temurin:21-jre
COPY target/goodskill.jar /app/goodskill.jar
WORKDIR /app
CMD ["java", "-Dspring.profiles.active=docker", "-Duser.timezone=GMT+08", "-jar", "goodskill.jar"]
