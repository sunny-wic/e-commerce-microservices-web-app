# OrderService

The **OrderService** is a backend service for managing orders in an e-commerce application. It provides APIs to
retrieve,
cancel and create orders.

## Features

- **Retrieve Orders**: Fetch all orders for a user.
- **Cancel Orders**: Cancel specific orders, including linked reservations.
- **Authentication**: Validates JWT tokens for secure access.

## Endpunkte

1. **Abrufen von Bestellungen**

    - **HTTP-Methode**: GET
    - **Pfad**: /orders

    - **Beschreibung**:
        - Liefert alle Bestellungen eines Benutzers basierend auf dem bereitgestellten Authorization-Token.

    - **Header**:
        - **Authorization**: Bearer <JWT-Token>
        - **Antworten**:

            - 200 OK: Liste der Bestellungen.
            - 401 UNAUTHORIZED: Token ist ungültig.
            - 404 NOT FOUND: Keine Bestellungen gefunden


2. **Bestellung stornieren**
    - **HTTP-Methode**: DELETE
    - **Pfad**: /orders/{orderId}
    - **Beschreibung**: Storniert eine Bestellung mit der angegebenen ID.
    - **Header**:
        - **Authorization**: Bearer <JWT-Token>
        - **Antworten**:
            - 204 NO CONTENT: Bestellung wurde erfolgreich storniert.
            - 401 UNAUTHORIZED: Token ist ungültig.
            - 403 FORBIDDEN: Keine Berechtigung zum Stornieren der Bestellung.
            - 404 NOT FOUND: Bestellung nicht gefunden.


3. **Bestellung erstellen**
    - **Asynchrone Methode**: process
    - **Beschreibung**: Erstellt eine Bestellung und speichert diese in der Datenbank ab.

## Sicherheitskonzept

- **JWT-Token-Validierung**:
    - Jeder API-Aufruf erfordert einen gültigen JWT-Token im Authorization-Header. Methoden zur Token-Verarbeitung:
        - validateToken(String authorizationHeaderValue): Überprüft die Gültigkeit des Tokens.
        - extractEmailFromJwt(String authorizationHeaderValue): Extrahiert die Benutzer-ID (Email) aus dem Token.
        - parseJwtToken(String authorizationHeaderValue): Analysiert das JWT und extrahiert die Claims.