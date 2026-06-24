# 使用 Java 21 运行环境
FROM eclipse-temurin:21-jre

# 设置容器内工作目录
WORKDIR /app

# 复制 gateway 的可执行 jar 到容器内
COPY target/cloud-gateway-0.0.1-SNAPSHOT.jar app.jar

# 暴露 gateway 端口
EXPOSE 8000

# 启动 gateway
ENTRYPOINT ["java", "-jar", "app.jar"]