# Spring Boot + Eureka demo (3 services)

## Requirements
- Java 17+
- Maven 3.8+

## Run
From the root folder, open 3 terminals and run:
1. `mvn -pl eureka-server spring-boot:run`
2. `mvn -pl product-service spring-boot:run`
3. `mvn -pl order-service spring-boot:run`

Eureka dashboard: http://localhost:8761

## Test endpoints (Postman)
- `GET http://localhost:8081/api/products` (list)
- `GET http://localhost:8081/api/products/1` (details)
- `POST http://localhost:8081/api/products` JSON `{ "name":"Tablet", "price":700 }`
- `DELETE http://localhost:8081/api/products/2`
- `POST http://localhost:8082/api/orders` JSON `{ "productId":1, "quantity":2 }`

Order Service calls Product Service using the Eureka service name (`product-service`) through a load-balanced RestTemplate.
