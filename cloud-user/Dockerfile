# 使用 Java 21 运行环境
FROM eclipse-temurin:21-jre

# 设置容器内工作目录
WORKDIR /app

# 复制已经打好的 Spring Boot 可执行 jar 到容器里
COPY target/cloud-user-0.0.1-SNAPSHOT.jar app.jar

# 暴露 cloud-user 服务端口
EXPOSE 8081

# 启动 Spring Boot 应用
ENTRYPOINT ["java", "-jar", "app.jar"]