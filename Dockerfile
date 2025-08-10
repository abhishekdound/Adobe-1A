# Adobe India Hackathon 2025 - Challenge 1a: Pure Java PDF Processing Solution
# Multi-stage build for optimized performance and size

# Build stage
FROM openjdk:17-jdk-slim as builder

# Set working directory
WORKDIR /app

# Install Maven
RUN apt-get update && apt-get install -y maven && rm -rf /var/lib/apt/lists/*

# Copy Maven files for dependency caching
COPY pom.xml .
COPY src ./src

# Build the application
RUN mvn clean package -DskipTests

# Runtime stage - optimized for performance
FROM openjdk:17-jre-slim

# Set environment variables for performance optimization
ENV JAVA_OPTS="-Xmx14g -Xms2g -XX:+UseG1GC -XX:MaxGCPauseMillis=100 -XX:+UseStringDeduplication"
ENV SPRING_PROFILES_ACTIVE=production

# Install curl for health checks
RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*

# Set working directory
WORKDIR /app

# Copy built JAR from builder stage
COPY --from=builder /app/target/*.jar app.jar

# Create directories for PDF processing
RUN mkdir -p /app/input /app/output /app/temp

# Set resource limits and performance optimizations (hints for runtime)
ENV OMP_NUM_THREADS=8
ENV MALLOC_ARENA_MAX=2

# Expose port
EXPOSE 8080

# Health check optimized for PDF processing workload
HEALTHCHECK --interval=30s --timeout=15s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8080/actuator/health || exit 1

# JVM tuning for PDF processing workloads
# - Large heap for processing big PDFs
# - G1GC for better latency
# - String deduplication to save memory
CMD ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]

# Metadata for Adobe Challenge
LABEL maintainer="Adobe Hackathon 2025"
LABEL description="Pure Java PDF Processing Solution - Challenge 1a"
LABEL version="1.0"
LABEL challenge="1a"
LABEL stack="Spring Boot + PDFBox"
LABEL performance="≤10s for 50-page PDF, ≤16GB RAM, 8 cores"