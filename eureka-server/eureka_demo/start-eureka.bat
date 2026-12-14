@echo off
set "JAVA_HOME=C:\Program Files\Java\jdk-21"
set "PATH=C:\tools\apache-maven-3.9.11\bin;%JAVA_HOME%\bin;%PATH%"
cd /d "%~dp0\eureka-server"
echo ========================================================
echo  Demarrage de Eureka Server (Port 8761)
echo  Dashboard: http://localhost:8761
echo ========================================================
mvn spring-boot:run
pause
