package edu.hm.dako.ecommerce;

import com.fasterxml.jackson.core.JsonProcessingException;
import edu.hm.dako.CheckoutServiceApi;
import edu.hm.dako.ecommerce.Entity.CartEntity;
import edu.hm.dako.ecommerce.Entity.CartItemEntity;
import edu.hm.dako.ecommerce.MockClasses.MockProductService;
import edu.hm.dako.ecommerce.MockClasses.MockReservationResponse;
import edu.hm.dako.ecommerce.MockClasses.MockReservationStatus;
import edu.hm.dako.model.Cart;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.jose4j.jwt.JwtClaims;
import org.jose4j.jwt.consumer.InvalidJwtException;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * This class implements the REST endpoints described in the
 * src/main/resources/checkout-openapi.yaml Open API specification.
 */
@ApplicationScoped

public class CheckoutService implements CheckoutServiceApi {

    private static final Logger LOGGER = Logger.getLogger(CheckoutService.class.getName());

    @Inject
    private KafkaService kafkaService;

    @Inject
    private DBService dbService;

    private boolean validateToken(final String authorizationHeaderValue) {
        // ApiClient apiClient = new ApiClient();
        //  apiClient.setBasePath("http://localhost:8081");
        // AuthenticationServiceApi authenticationServiceApi = new AuthenticationServiceApi(apiClient);

        LOGGER.info("Need to validate token " + authorizationHeaderValue);
        // extract token fromauthorizationHeaderValue
        //authenticationServiceApi.validate(token); -- once possible
        return true;
    }

    @Override
    public void reserveCart(final Cart cart, final String authorizationHeaderValue) {
        // Eingabedaten validieren
        try {
            if (cart == null || cart.getCartItems() == null || cart.getCartItems().isEmpty()) {
                throw new WebApplicationException(Response.status(Response.Status.BAD_REQUEST)
                        .entity("Cart or CartItems cannot be null or empty").build());
            }
        } catch (WebApplicationException e) {
            LOGGER.severe("Validation error: " + e.getMessage());
            throw e;
        }

        // Token validieren
        String userId;
        try {
            if (authorizationHeaderValue == null || authorizationHeaderValue.isEmpty()) {
                throw new WebApplicationException(Response.status(Response.Status.UNAUTHORIZED)
                        .entity("Authorization header is missing").build());
            }
            userId = extractEmailFromJwt(authorizationHeaderValue);
        } catch (WebApplicationException e) {
            LOGGER.severe("Token validation error: " + e.getMessage());
            throw e;
        } catch (Exception e) {
            LOGGER.severe("Unexpected token validation error: " + e.getMessage());
            throw new WebApplicationException(Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Unexpected error during token validation").build());
        }

        // CartEntity erstellen und speichern
        CartEntity savedCart;
        try {
            CartEntity cartEntity = convertToCartEntity(cart, userId);
            savedCart = dbService.createCart(cartEntity, userId);
        } catch (Exception e) {
            LOGGER.severe("Database error during cart creation: " + e.getMessage());
            throw new WebApplicationException(Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Failed to create cart in the database").build());
        }

        // Reservierung durchführen
        MockReservationResponse reservationResponse;
        try {
            MockProductService mockProductService = new MockProductService();
            reservationResponse = mockProductService.reserveCart(savedCart);
            if (reservationResponse.getStatus() != MockReservationStatus.SUCCESS) {
                throw new WebApplicationException(Response.status(Response.Status.BAD_REQUEST)
                        .entity("Reservation failed").build());
            }
        } catch (WebApplicationException e) {
            LOGGER.severe("Reservation error: " + e.getMessage());
            throw e;
        } catch (Exception e) {
            LOGGER.severe("Unexpected reservation error: " + e.getMessage());
            throw new WebApplicationException(Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Unexpected error during reservation").build());
        }

        // Reservierungs-ID speichern
        try {
            savedCart.setReservationId(reservationResponse.getReservationId());
            dbService.updateCart(savedCart);
        } catch (Exception e) {
            LOGGER.severe("Database error during reservation update: " + e.getMessage());
            throw new WebApplicationException(Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Failed to update cart with reservation ID").build());
        }

        // Kafka-Nachricht senden
        try {
            kafkaService.publishCloudEvent(savedCart.getReservationId().toString());
        } catch (JsonProcessingException e) {
            LOGGER.severe("Kafka message error: " + e.getMessage());
            throw new WebApplicationException(Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Failed to send Kafka message").build());
        }
    }

    /**
     * Parses a JWT token from the provided Authorization header value and extracts its claims.
     *
     * @param authorizationHeaderValue the value of the Authorization header containing the JWT token,
     *                                 typically in the format "Bearer <token>".
     * @return a @link JwtClaims object containing the parsed claims from the JWT token.
     * @throws InvalidJwtException if the token cannot be parsed or is invalid.
     *                             <p>
     *                             This method performs the following steps:
     *                             1. Extracts the JWT token from the Authorization header using the @code extractTokenFromAuthorizationHeaderValue method.
     *                             2. Decodes the payload (second part of the JWT token) from Base64 URL format to a JSON string.
     *                             3. Parses the JSON string into a @link JwtClaims object.
     */
    public JwtClaims parseJwtToken(String authorizationHeaderValue) throws InvalidJwtException {
        String extractedToken = extractTokenFromAuthorizationHeaderValue(authorizationHeaderValue);
        String tokenInfo = new String(Base64.getUrlDecoder().decode(extractedToken.split("\\.")[1]),
                StandardCharsets.UTF_8);
        return JwtClaims.parse(tokenInfo);
    }

    /**
     * Extracts the JWT token from the provided Authorization header value.
     *
     * @param authorizationHeaderValue the value of the Authorization header,
     *                                 typically in the format "Bearer <token>
     * @return the extracted token as a @link String
     * @throws WebApplicationException if the Authorization header is null or empty,
     *                                 with a 401 Unauthorized status.
     *                                 This method checks if the Authorization header starts with the prefix "Bearer".
     *                                 If present, the prefix is removed to extract the token. If no prefix is found,
     *                                 the entire value is returned as the token.
     */
    public String extractTokenFromAuthorizationHeaderValue(String authorizationHeaderValue) {
        if (authorizationHeaderValue == null || authorizationHeaderValue.isEmpty()) {
            throw new WebApplicationException(Response.status(Response.Status.UNAUTHORIZED)
                    .entity("Authorization header is missing or empty").build());
        }
        String extractedToken = authorizationHeaderValue;
        if (authorizationHeaderValue.startsWith("Bearer")) {
            extractedToken = authorizationHeaderValue.substring("Bearer ".length());
        }
        return extractedToken;
    }

    /**
     * Extracts the email address from a JWT token provided in the Authorization header.
     *
     * @param authorizationHeaderValue the value of the Authorization header containing the JWT token,
     *                                 typically in the format "Bearer <token>".
     * @return the extracted email address as a @link String.
     * @throws WebApplicationException if the JWT token is invalid or cannot be parsed,
     *                                 with a 401 Unauthorized status.
     *                                 <p>
     *                                 This method performs the following steps:
     *                                 1. Parses the JWT token using the {@code parseJwtToken} method.
     *                                 2. Extracts the "upn" claim, which contains the email address, from the parsed claims.
     */
    public String extractEmailFromJwt(String authorizationHeaderValue) {
        // JWT parsen
        JwtClaims claims;
        try {
            claims = parseJwtToken(authorizationHeaderValue);
        } catch (InvalidJwtException e) {
            throw new WebApplicationException(e, Response.status(401).build());
        }

        // E-Mail-Adresse aus den Claims extrahieren
        return (String) claims.getClaimValue("upn");
    }

    private CartEntity convertToCartEntity(Cart cart, String userId) {
        CartEntity cartEntity = new CartEntity();
        cartEntity.setUserid(userId); // Setze die User-ID direkt aus dem Parameter

        // Konvertiere CartItems zu CartItemEntities
        List<CartItemEntity> cartItemEntities = cart.getCartItems().stream().map(cartItem -> {
            CartItemEntity cartItemEntity = new CartItemEntity();
            cartItemEntity.setItemId(cartItemEntity.getItemId());
            cartItemEntity.setName(cartItem.getName()); // Setze den Namen, falls vorhanden
            cartItemEntity.setAmount(cartItem.getAmount());
            return cartItemEntity;
        }).collect(Collectors.toList());

        // Füge die Liste der CartItems zur CartEntity hinzu
        cartEntity.setCartItems(cartItemEntities);
        return cartEntity;
    }
}
