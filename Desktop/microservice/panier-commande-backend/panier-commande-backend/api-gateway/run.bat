@echo off
set "JAVA_HOME=C:\Program Files\Java\jdk-21"
set "PATH=C:\tools\apache-maven-3.9.11\bin;%JAVA_HOME%\bin;%PATH%"
mvn spring-boot:run
pause
