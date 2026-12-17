# Image d'exécution : copie le Fat-JAR produit par ./mvnw clean package
FROM eclipse-temurin:17-jre

WORKDIR /app

RUN groupadd -g 10001 taskflow \
    && useradd -u 10001 -g taskflow -M -s /usr/sbin/nologin taskflow \
    && mkdir -p /app/logs /data /exports \
    && chown -R 10001:10001 /app /data /exports

COPY --chown=10001:10001 target/taskflow-1.2.0.jar /app/taskflow.jar

USER 10001:10001

ENV APP_ENV=prod \
    TASKFLOW_DONNEES=/data/taches.csv \
    TASKFLOW_EXPORTS=/exports

ENTRYPOINT ["java", "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8", "-jar", "/app/taskflow.jar"]
