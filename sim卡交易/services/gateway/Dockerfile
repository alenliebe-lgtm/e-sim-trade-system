FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /app
COPY pom.xml .
COPY services/common/pom.xml services/common/
COPY services/common/src services/common/src/
COPY services/gateway/pom.xml services/gateway/
COPY services/gateway/src services/gateway/src/
RUN mvn clean package -pl services/gateway -am -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/services/gateway/target/*.jar app.jar
EXPOSE 8888
ENTRYPOINT ["java", "-jar", "app.jar"]
