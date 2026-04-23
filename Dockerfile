FROM eclipse-temurin:17-jre

WORKDIR /app

ENV TZ=Asia/Shanghai

# 从构建阶段复制 jar 包
COPY ./target/easycloud-0.0.1-SNAPSHOT.jar /app/app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]