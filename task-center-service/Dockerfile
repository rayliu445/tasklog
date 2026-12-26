FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY task-log-starter ./task-log-starter
COPY task-center-service ./task-center-service
RUN sed -i '/<module>order-service<\/module>/d' pom.xml && mvn -q -pl task-center-service -am package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/task-center-service/target/task-center-service-*.jar app.jar
EXPOSE 8081
ENV JAVA_OPTS=""
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
