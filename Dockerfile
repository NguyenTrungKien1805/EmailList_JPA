# Giai đoạn 1: Build file .war bằng Maven và Java 24
FROM maven:3.9.9-eclipse-temurin-24 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Giai đoạn 2: Chạy file .war trên Tomcat 11
FROM tomcat:11.0-jdk24-temurin
# Xóa ứng dụng mặc định của Tomcat để web chạy thẳng ở đường dẫn gốc "/"
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=build /app/target/*.war /usr/local/tomcat/webapps/ROOT.war

EXPOSE 8080
CMD ["catalina.sh", "run"]