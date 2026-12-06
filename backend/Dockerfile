FROM bellsoft/liberica-openjdk-debian:27 AS build
WORKDIR /app
COPY mvnw pom.xml ./
COPY .mvn .mvn
COPY src src
RUN sh mvnw -B clean package -DskipTests

FROM bellsoft/liberica-openjre-debian:27 AS green-charge-app
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=70", "-jar", "app.jar"]