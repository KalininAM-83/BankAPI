FROM openjdk:21-ea-1-jdk

# Устанавливаем рабочую директорию
WORKDIR /app

# Копипуем собранный jar-файл (предполагается что проект уже собран)
COPY target/BankAPI-0.0.1-SNAPSHOT.jar app.jar

# Указываем команду запуска
ENTRYPOINT ["java", "-jar", "app.jar"]