# Build stage
FROM maven:3.9-eclipse-temurin-21-alpine AS builder
WORKDIR /hotel-management
COPY pom.xml .
RUN mvn dependency:go-offline
COPY src ./src
RUN mvn clean package -DskipTests

# Creating final production image
FROM amazoncorretto:21
WORKDIR /hotel-management
COPY --from=builder /hotel-management/target/hotel-management-0.0.1-SNAPSHOT.jar hotel-management.jar
EXPOSE 4040
ENTRYPOINT ["java", "-jar", "hotel-management.jar"]