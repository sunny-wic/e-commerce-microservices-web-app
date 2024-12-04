Checkout Service

Der Checkout Service verarbeitet die Warenkörbe der Nutzer, 
reserviert Produktdaten über den Product Service und sendet Bestellinformationen über eine message-driven Architektur (Kafka) an den Order Service.


Features

Empfängt Warenkorbdaten vom Aggregation Service.
Reserviert Produkte über den Product Service.
Sendet Reservierungsinformationen und Bestellungen an den Order Service über Kafka.
Validiert Benutzer-Tokens zur Autorisierung.

API-Endpunkte


1. Reserviere Warenkorb

   Beschreibung: Empfängt den Warenkorb des Nutzers und reserviert die Produkte über den Product Service.

   Endpoint: /checkout/reserve
   Methode: POST

   Antwort-Codes:
   200 OK: Reservierung erfolgreich.
   400 Bad Request: Ungültige oder fehlende Warenkorbdaten.
   401 Unauthorized: Token-Validierung fehlgeschlagen.


Sicherheitskonzept


JWT-Token-Validierung:

Jeder API-Aufruf erfordert einen gültigen JWT-Token im Authorization-Header. Methoden zur Token-Verarbeitung:

validateToken(String authorizationHeaderValue): Überprüft die Gültigkeit des Tokens.
extractEmailFromJwt(String authorizationHeaderValue): Extrahiert die Benutzer-ID (Email) aus dem Token.
parseJwtToken(String authorizationHeaderValue): Analysiert das JWT und extrahiert die Claims.