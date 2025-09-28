# ------- build stage for spring boot service -------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY pom.xml .
RUN mvn -q -e -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -q -DskipTests package

# ------- runtime stage --------
FROM eclipse-temurin:21-jre
# install tesseract (includes English traineddata)
RUN apt-get update && apt-get install -y --no-install-recommends tesseract-ocr \
&& rm -rf /var/lib/apt/lists/*
WORKDIR /app
# app dir for saved files
RUN mkdir -p /app/var/receipts
COPY --from=build /src/target/*.jar /app/app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]