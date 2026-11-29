FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B clean package

FROM tomcat:11.0-jdk17-temurin
RUN rm -rf /usr/local/tomcat/webapps/* && mkdir -p /var/data/research-platform-uploads
COPY --from=build /app/target/research-platform.war /usr/local/tomcat/webapps/ROOT.war

ENV UPLOAD_DIRECTORY=/var/data/research-platform-uploads
ENV UPLOAD_MAX_BYTES=52428800

EXPOSE 8080
CMD ["sh", "-c", "sed -i \"s/port=\\\"8080\\\"/port=\\\"${PORT:-8080}\\\"/\" /usr/local/tomcat/conf/server.xml && exec catalina.sh run"]
