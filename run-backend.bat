@echo off
set "JAVA_HOME=C:\Users\32014\dev\tools\jdk\jdk-17.0.2"
set "MAVEN_HOME=C:\Users\32014\dev\tools\maven\apache-maven-3.9.9"
set "BACKEND_DIR=%~dp0backend"
set "BACKEND_JAR=%BACKEND_DIR%\target\ich-backend-0.0.1-SNAPSHOT.jar"
if not defined DB_USERNAME set "DB_USERNAME=root"
if not defined DB_PASSWORD set "DB_PASSWORD=123456"
if not defined JWT_SECRET set "JWT_SECRET=chuzhou-ich-local-development-secret-0123456789"
if not defined SERVER_PORT set "SERVER_PORT=8081"

if exist "%BACKEND_JAR%" (
    java -jar "%BACKEND_JAR%"
) else (
    mvn spring-boot:run
)
