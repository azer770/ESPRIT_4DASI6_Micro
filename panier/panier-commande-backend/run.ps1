$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
$env:PATH = "C:\tools\apache-maven-3.9.11\bin;$env:JAVA_HOME\bin;$env:PATH"
Write-Host "========================================================" -ForegroundColor Cyan
Write-Host " Demarrage du microservice Panier-Commande (Port 8082)" -ForegroundColor Cyan
Write-Host "========================================================" -ForegroundColor Cyan
mvn spring-boot:run
