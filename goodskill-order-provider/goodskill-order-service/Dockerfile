FROM eclipse-temurin:21-jre
COPY target/goodskill-order-service.jar /app/goodskill-order-service.jar
WORKDIR /app
CMD ["java", "-Dspring.profiles.active=docker", "-Duser.timezone=GMT+08", "-jar", "goodskill-order-service.jar"]
