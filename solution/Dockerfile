FROM --platform=linux/amd64 gradle:8.5-jdk17 AS build

WORKDIR /app

COPY solution/build.gradle solution/settings.gradle ./
COPY solution/src ./src

RUN gradle bootJar --no-daemon -x test

FROM --platform=linux/amd64 bellsoft/liberica-openjre-alpine:17
WORKDIR /app

RUN apk add --no-cache curl

COPY --from=build /app/build/libs/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]