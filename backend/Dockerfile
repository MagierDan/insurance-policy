FROM amazoncorretto:25-alpine
LABEL maintainer="Dan MAGIER <dan@heiwa-it.com>"

ARG BUILD=app/build
COPY ${BUILD}/libs /app/lib
COPY ${BUILD}/classes /app

RUN addgroup -S spring && adduser -S spring -G spring \
&& chown -R spring:spring /app && chmod -R 750 /app
USER spring:spring

ENTRYPOINT ["java","-XX:MaxRAMPercentage=75.0","-XX:+UseG1GC","-cp","/app:/app/lib/*","com.tinubu.insurance.policy.Application"]
