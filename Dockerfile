# Stage 1 : Compilation et assemblage du Fat-JAR avec Maven Wrapper
FROM eclipse-temurin:17-jdk-alpine AS build

WORKDIR /build

COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B dependency:go-offline

COPY src/ src/
RUN ./mvnw -B clean package -DskipTests \
    && cp target/taskflow-*.jar /build/taskflow.jar

# Stage 2 : Image d'exécution minimale et non-root
FROM eclipse-temurin:17-jre-alpine AS runtime

WORKDIR /app

RUN addgroup -g 10001 -S taskflow \
    && adduser -u 10001 -S -G taskflow taskflow \
    && mkdir -p /app/logs /data /exports \
    && chown -R 10001:10001 /app /data /exports

COPY --from=build --chown=10001:10001 /build/taskflow.jar /app/taskflow.jar

USER 10001:10001

ENV APP_ENV=prod \
    TASKFLOW_DONNEES=/data/taches.csv \
    TASKFLOW_EXPORTS=/exports

ENTRYPOINT ["java", "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8", "-jar", "/app/taskflow.jar"]
