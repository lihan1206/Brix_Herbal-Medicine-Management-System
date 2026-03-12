# Build stage (use JDK base and install maven via apk to avoid pulling maven image)
FROM docker.m.daocloud.io/library/maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY settings.xml /usr/share/maven/ref/settings.xml
COPY pom.xml .
COPY src ./src
RUN mvn -s /usr/share/maven/ref/settings.xml dependency:go-offline
RUN mvn -s /usr/share/maven/ref/settings.xml -B -DskipTests package

# Run stage
FROM docker.m.daocloud.io/library/eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
