FROM openjdk:21
WORKDIR /app
COPY target/JardamchyBot-1.0-SNAPSHOT-jar-with-dependencies.jar /app/HeadHunterAutoPoster.jar
CMD ["java", "-jar", "HeadHunterAutoPoster.jar"]