# Render 배포용 이미지 (Render는 Java를 Docker로 배포)
# 1단계: Gradle로 실행용 jar 빌드 (테스트는 CI에서 이미 돌리므로 생략)
FROM eclipse-temurin:17-jdk AS build
WORKDIR /app
COPY . .
RUN chmod +x gradlew && ./gradlew bootJar -x test --no-daemon

# 2단계: 실행에 필요한 JRE + jar만 담아 이미지 크기를 줄임
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/build/libs/*.jar app.jar

# 무료 플랜 메모리(512MB)를 넘지 않게 힙을 컨테이너 메모리의 75%로 제한
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75"

# Render가 PORT 환경변수로 포트를 알려줌 (application.yaml의 server.port: ${PORT:8080})
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
