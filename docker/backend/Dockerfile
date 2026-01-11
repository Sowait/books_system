FROM maven:3.8.7-eclipse-temurin-11 AS builder
WORKDIR /workspace
COPY backend /workspace/backend
RUN mvn -f /workspace/backend/pom.xml -DskipTests package

FROM eclipse-temurin:11-jre
WORKDIR /app
COPY --from=builder /workspace/backend/target/books-system-1.0.0.jar /app/books-system.jar
ENV TZ=Asia/Shanghai
ENV LANG=C.UTF-8
ENV LC_ALL=C.UTF-8
ENV JAVA_TOOL_OPTIONS=-Dfile.encoding=UTF-8
ENV SERVER_PORT=8080
EXPOSE 8080
CMD ["sh","-c","java -jar /app/books-system.jar"]
