# Checkout Service for the Distributed E-Commerce Project

## Overview
The Checkout Service processes user shopping carts, reserves product data via the Product Service, and sends order information to the Order Service through a message-driven architecture (Kafka).

## Features
- **Token Validation**: Validates user authorization tokens for secure transactions.
- **Shopping Cart Processing**: Receives and processes the shopping cart data.
- **Product Reservation**: Communicates with the ProductService to reserve selected products.
- **Order Messaging**: Sends order details to the Order Service using Kafka messaging.

## Building the Service
To build the Checkout Service, navigate to the root folder of the project and run the following Maven wrapper command:

    mvnw -f ./checkout-service/pom.xml clean verify

## Prerequisites
Before starting the Checkout Service, ensure the following services are up and running:
- **Kafka Server**: Required for messaging and order processing. Refer to the project's main [README.md](../README.md) for instructions on starting the Kafka server using Docker Compose.

## Starting the Service
To start the Checkout Service in development mode, navigate to the root folder of the project and execute the following command:

    mvnw -f ./checkout-service/pom.xml quarkus:dev

## Architecture
The Checkout Service is structured into several components to optimize the checkout process:
- **KafkaService**: Handles the communication with Kafka for sending order messages.
- **Converter**: Converts between entity models and DTOs for efficient data handling.
- **TokenValidation**: Ensures the security of transactions by validating user tokens.
- **ReservationService**: Coordinates with the ProductService for product reservations.
- **DBService**: Manages shopping cart data in-memory.

## Additional Architectural Decisions and Rationales

### Utilizing Kafka Messaging System
- **Asynchronous Communication**: Kafka enables reliable asynchronous communication between different services. This is crucial for order processing, where timely processing and delivery of order data are essential.
- **Scalability and Reliability**: Kafka is known for its high scalability and reliability, making it an ideal choice for handling large volumes of messages without losing performance, which is vital for a robust e-commerce system.

#### Modularization and Single Responsibility Principle
- **Clarity and Maintainability**: By dividing the Checkout Service into distinct classes like `KafkaService`, `TokenValidation`, `ReservationService`, and `Converter`, each class is dedicated to a specific functionality. This modular approach aligns with the Single Responsibility Principle, making the code more readable, maintainable, and easier to debug.
- **Ease of Unit Testing**: Separate classes allow for more straightforward and focused unit testing. Each class can be independently tested for its specific functionality, leading to more effective and efficient testing processes.

### Token Validation for Security
- **Enhanced Security**: Validating tokens for each transaction ensures secure access and prevents unauthorized actions, an essential aspect of e-commerce applications.
- **Compliance with Best Practices**: Token validation aligns with industry best practices for authentication and authorization, maintaining the integrity and trust of the service.
