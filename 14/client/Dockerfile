FROM bellsoft/liberica-openjdk-alpine:17.0.12 AS builder
WORKDIR /opt/application
ARG JAR_FILE=target/viewer-app-1.0.0.jar
COPY ${JAR_FILE} application.jar
RUN java -Djarmode=layertools -jar application.jar extract

FROM bellsoft/liberica-openjdk-alpine:17.0.12
ENV PORT=8085
WORKDIR /opt/application

COPY --from=builder /opt/application/spring-boot-loader/ ./
COPY --from=builder /opt/application/dependencies/ ./
COPY --from=builder /opt/application/snapshot-dependencies/ ./
COPY --from=builder /opt/application/application/ ./

ENTRYPOINT ["java", "-Dspring.profiles.active=prod", "org.springframework.boot.loader.launch.PropertiesLauncher"]