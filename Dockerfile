# Runtime image: copy prebuilt jar from target/
FROM eclipse-temurin:17-jre
WORKDIR /app

# Defaults; overridden in docker-compose
ENV JAVA_OPTS="-Xms256m -Xmx512m"
ENV DB_URL="jdbc:postgresql://db:5432/kamvithy"
ENV DB_USERNAME="postgres"
ENV DB_PASSWORD="postgres"
ENV UPLOAD_DIR="/data/uploads"

# Persistent uploads
VOLUME ["/data/uploads"]

# Copy the prebuilt jar (ensure `mvn -DskipTests package` was run locally or jar exists in target/)
COPY target/*.jar /app/app.jar

EXPOSE 8080

ENTRYPOINT ["sh","-c","java $JAVA_OPTS -jar /app/app.jar"]
