# Build stage
FROM maven:3.9-eclipse-temurin-21-alpine AS builder
WORKDIR /hotel_management
COPY . .
RUN mvn clean package -DskipTests

# Creating final production image
FROM eclipse-temurin:21-jre-alpine
WORKDIR /hotel_management
COPY --from=builder /hotel_management/target/*.jar hotel_management.jar
EXPOSE 4040
ENTRYPOINT ["java", "-jar", "hotel-management.jar"]