FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
COPY common/pom.xml common/pom.xml
COPY auth/pom.xml auth/pom.xml
COPY workflow/pom.xml workflow/pom.xml
COPY agent/pom.xml agent/pom.xml
COPY provider/pom.xml provider/pom.xml
COPY upload/pom.xml upload/pom.xml
COPY analytics/pom.xml analytics/pom.xml
COPY dashboard/pom.xml dashboard/pom.xml
COPY app/pom.xml app/pom.xml
RUN mvn -B -ntp -pl app -am dependency:go-offline
COPY common common
COPY auth auth
COPY workflow workflow
COPY agent agent
COPY provider provider
COPY upload upload
COPY analytics analytics
COPY dashboard dashboard
COPY app app
COPY src src
RUN mvn -B -ntp -pl app -am clean package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /opt/app
RUN groupadd --system app && useradd --system --gid app --home-dir /opt/app app
COPY --from=build /workspace/app/target/app-0.1.0-SNAPSHOT.jar /opt/app/app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "/opt/app/app.jar"]
