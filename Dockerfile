
# Use an official Maven image with JDK 17 for build stage
FROM maven:3.8.6-eclipse-temurin-17 AS build

# Set the working directory
WORKDIR /app

# Copy the Maven project source code
COPY . .

# Copy your settings.xml if needed
COPY settings.xml /root/.m2/settings.xml

# Build the application with Maven, skipping tests
RUN mvn clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:17-jdk-jammy

# Set the working directory
WORKDIR /app

# Copy the compiled JAR file from the build stage
COPY --from=build /app/master-service_web/target/cv_master-service.jar /app/app.jar

# Expose the application port
EXPOSE 8081

# Command to run the application
CMD ["java", "-jar", "app.jar"]
