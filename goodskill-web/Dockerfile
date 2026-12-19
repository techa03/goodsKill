FROM eclipse-temurin:21-jre
COPY target/goodskill-web.jar /app/goodskill-web.jar
WORKDIR /app
CMD ["java", "-Dspring.profiles.active=docker", "-Duser.timezone=GMT+08", "-jar", "goodskill-web.jar"]
