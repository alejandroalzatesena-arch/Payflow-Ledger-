FROM eclipse-temurin:21-jre-alpine

WORKDIR /app
ENV JAVA_OPTS="-Xms256m -Xmx512m"

RUN addgroup -S appgroup && adduser -S appuser -G appgroup

COPY target/*.jar app.jar

USER appuser:appgroup

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
