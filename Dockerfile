# ===== Этап сборки =====
FROM maven:3.9-eclipse-temurin-25-alpine AS build

WORKDIR /app

# Копируем POM для кеширования зависимостей
COPY pom.xml .

# Скачиваем зависимости (кешируем отдельно)
RUN mvn dependency:go-offline -B

# Копируем исходный код
COPY src ./src

# Собираем приложение (тесты гоняем в CI, в образе — пропускаем)
RUN mvn clean package -DskipTests

# ===== Этап выполнения =====
FROM eclipse-temurin:25-jre-alpine

WORKDIR /app

# Создаём не-root пользователя
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

# Копируем JAR
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8095

ENTRYPOINT ["java", "-jar", "app.jar"]