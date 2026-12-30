FROM maven:3.9-eclipse-temurin-17-alpine AS build
WORKDIR /app
COPY pom.xml ./
RUN mvn -q -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
RUN mkdir -p /data
ENV PORT=8080
ENV PHOTOS_DIR=/data/photos
ENV VISITS_FILE=/data/visits.txt
VOLUME ["/data"]
EXPOSE 8080
CMD ["sh", "-c", "java -jar app.jar"]
