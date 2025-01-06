# ProductService

The **ProductService** is a backend service designed for managing products in an e-commerce application. It provides APIs to retrieve, add, and manage product reservations.

## Features

- **Get Products**: Fetch all available products.
- **Add Products**: Add new products to the catalog.
- **Reserve Products**: Reserve specific products and ensure stock availability.
- **Confirm Reservations**: Confirm reservations by updating its status.
- **Delete Reservations**: Cancel reservations and restore stock.
- **Authentication and Authorization**: Validates JWT tokens for secure access.

## Endpoints

### 1. Get Products
- **HTTP Method**: `GET`
- **Path**: `/products`
- **Description**: Retrieves a list of all products.
- **Headers**:
    - `Authorization`: Bearer `<JWT-Token>`
- **Responses**:
    - `200 OK`: List of products.

### 2. Add Product
- **HTTP Method**: `POST`
- **Path**: `/products`
- **Description**: Adds a new product to the database.
- **Headers**:
    - `Authorization`: Bearer `<JWT-Token>`
- **Body**:
    - A JSON object representing the product.
- **Responses**:
    - `201 CREATED`: Product successfully added.
    - `401 UNAUTHORIZED`: Invalid token.
    - `403 FORBIDDEN`: User lacks necessary permissions.

### 3. Reserve Product
- **HTTP Method**: `POST`
- **Path**: `/reservations`
- **Description**: Reserves specified items and checks stock availability.
- **Headers**:
    - `Authorization`: Bearer `<JWT-Token>`
- **Body**:
    - A JSON object with reservation details.
- **Responses**:
    - `201 CREATED`: Reservation successfully created.
    - `401 UNAUTHORIZED`: Invalid token.
    - `404 NOT FOUND`: Product or stock unavailable.

### 4. Confirm Reservation
- **HTTP Method**: `PUT`
- **Path**: `/reservations/{id}`
- **Description**: Confirms a reservation by updating its status. 
- **Headers**:
    - `Authorization`: Bearer `<JWT-Token>`
- **Responses**:
    - `200 OK`: Reservation successfully confirmed.
    - `401 UNAUTHORIZED`: Invalid token.
    - `409 CONFLICT`: Reservation already confirmed.

### 5. Delete Reservation
- **HTTP Method**: `DELETE`
- **Path**: `/reservations/{id}`
- **Description**: Deletes a reservation and restores stock.
- **Headers**:
    - `Authorization`: Bearer `<JWT-Token>`
- **Responses**:
    - `200 OK`: Reservation successfully deleted.
    - `401 UNAUTHORIZED`: Invalid token.
    - `404 NOT FOUND`: Reservation not found.

## Security

- **JWT Token Validation**:
    - Each API call requires a valid JWT token in the `Authorization` header.
    - Token Processing Methods:
        - `validateToken(String authorizationHeaderValue)`: Verifies the token validity.
        - `extractEmailFromJwt(String authorizationHeaderValue)`: Extracts the user's email from the token.
        - `extractRoleFromJwt(String authorizationHeaderValue)`: Retrieves the user role from the token.
        - `parseJwtToken(String authorizationHeaderValue)`: Parses and validates the JWT.

## Error Handling

Standardized error responses are provided for common error scenarios:
- **401 UNAUTHORIZED**: When the token is missing or invalid.
- **403 FORBIDDEN**: When the user lacks necessary permissions.
- **404 NOT FOUND**: When the resource is not found.
- **409 CONFLICT**: When a reservation is already confirmed and cannot be confirmed again.

---

## Database

The database entity used for the **ProductService** is called `ProductEntity`. It represents a product in the catalog and contains the following fields:

- **id**: Unique identifier for the product, automatically generated.
- **name**: The name of the product.
- **price**: The price of the product.
- **shortDescription**: A brief description of the product.
- **description**: A detailed description of the product.
- **productType**: The type/category of the product (e.g., electronics, clothing).
- **availableStock**: The quantity of the product available in stock.

Another entity is `ReservationEntity`, which represents a reservation made for a product. It contains:

- **id**: Unique identifier for the reservation.
- **reservationProductItems**: A list of reserved products along with their quantities.
- **reservationStatus**: The current status of the reservation (e.g., pending, confirmed).
- **userId**: The user who made the reservation.

The`ReservationProductItems` entity represents the individual items in a reservation. It contains:

- **id**: Unique identifier for the reservation item.
- **reservationId**: Foreign key that references the reservation this item belongs to.
- **productId**: Foreign key that references the product being reserved.
- **quantity**: The quantity of the product reserved.

---
