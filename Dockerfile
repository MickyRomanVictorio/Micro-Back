FROM openjdk:21-slim
WORKDIR /app
RUN mkdir /app/storage
ARG JAR_FILE=target/*.jar
COPY ${JAR_FILE} app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]