package edu.hm.dako.ecommerce;

import com.fasterxml.jackson.core.JsonProcessingException;
import edu.hm.dako.ApiException;
import edu.hm.dako.CheckoutServiceApi;
import edu.hm.dako.ecommerce.Entity.CartEntity;
import edu.hm.dako.ecommerce.Services.Converter;
import edu.hm.dako.ecommerce.Services.KafkaService;
import edu.hm.dako.ecommerce.Services.ReservationService;
import edu.hm.dako.ecommerce.Services.TokenValidation;
import edu.hm.dako.model.Cart;
import edu.hm.dako.model.Problem;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.util.logging.Logger;

/**
 * This class implements the REST endpoints described in the
 * src/main/resources/checkout-openapi.yaml Open API specification.
 */
@ApplicationScoped
@Transactional
public class CheckoutService implements CheckoutServiceApi {

    private static final Logger LOGGER = Logger.getLogger(CheckoutService.class.getName());

    @Inject
    private KafkaService kafkaService;

    @Inject
    private DBService dbService;

    @Inject
    private Converter converter;

    @Inject
    private ReservationService reservationService;

    @Inject
    private TokenValidation tokenValidation;

    /**
     * Perform the checkout process for a given shopping cart.
     *
     * @param cart                     The shopping cart to process.
     * @param authorizationHeaderValue The authorization token.
     * @return The updated cart with a reservation ID.
     */
    @Override
    public Cart checkoutCarts(Cart cart, String authorizationHeaderValue) {
        // Validate the input cart
        validateCart(cart);
        LOGGER.info("1");

        tokenValidation.validateToken(authorizationHeaderValue);
        LOGGER.info("2");

        // Validate the authorization token and extract user ID
        String userId = validateAndExtractUserId(authorizationHeaderValue);
        LOGGER.info("3");
        // Prepare and store the cart entity in the database
        CartEntity savedCart = prepareAndStoreCart(cart, userId);
        LOGGER.info("4");
        LOGGER.info("Product id " + savedCart.getCartItems().getFirst().getProductId());
        // Process reservation for the cart
        Cart cartWithReservationId = processReservation(savedCart, authorizationHeaderValue);
        LOGGER.info("5");
        // Send the cart with reservation to Kafka
        sendCartToKafka(cartWithReservationId);

        LOGGER.info("Checkout process completed successfully.");
        return cartWithReservationId;
    }

    /**
     * Validates the input cart.
     *
     * @param cart The cart to validate.
     * @throws WebApplicationException if the cart is null or invalid.
     */
    private void validateCart(Cart cart) {
        if (cart == null || cart.getCartItems() == null || cart.getCartItems().isEmpty()) {
            throw new WebApplicationException(
                    Response.status(Response.Status.BAD_REQUEST)
                            .entity(badRequestCartEmptyOrInvalid)
                            .build()
            );
        }
    }

    /**
     * Validates the authorization token and extracts the user ID.
     *
     * @param authorizationHeaderValue The authorization token.
     * @return The extracted user ID.
     * @throws WebApplicationException if the token is invalid.
     */
    private String validateAndExtractUserId(String authorizationHeaderValue) {
        if (authorizationHeaderValue == null || authorizationHeaderValue.isEmpty()) {
            throw new WebApplicationException(
                    Response.status(Response.Status.UNAUTHORIZED)
                            .entity(unauthorizedAccess)
                            .build()
            );
        }

        tokenValidation.validateToken(authorizationHeaderValue);

        try {
            return tokenValidation.extractEmailFromJwt(authorizationHeaderValue);
        } catch (Exception e) {
            LOGGER.severe("Token validation failed: " + e.getMessage());
            throw new WebApplicationException(
                    Response.status(Response.Status.UNAUTHORIZED)
                            .entity(unauthorized)
                            .build()
            );
        }
    }

    /**
     * Prepares and stores the cart entity in the database.
     *
     * @param cart   The input cart.
     * @param userId The user ID.
     * @return The saved cart entity.
     * @throws WebApplicationException if there is a database error.
     */
    private CartEntity prepareAndStoreCart(Cart cart, String userId) {
        try {
            CartEntity cartEntity = converter.mapToCartEntity(cart, userId);
            CartEntity savedCart = dbService.createCart(cartEntity, userId);
            return savedCart;
        } catch (Exception e) {
            LOGGER.severe("Database error during cart creation: " + e.getMessage());
            throw new WebApplicationException(
                    Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                            .entity(unexpectedError)
                            .build()
            );
        }
    }

    /**
     * Processes the reservation for the cart.
     *
     * @param cartEntity               The cart entity to process.
     * @param authorizationHeaderValue The authorization token.
     * @return The updated cart with a reservation ID.
     * @throws WebApplicationException if there is an API error.
     */
    private Cart processReservation(CartEntity cartEntity, String authorizationHeaderValue) {
        try {
            LOGGER.info("Processing Reservation for UserId: " + cartEntity.getUserid());
            LOGGER.info("Cart Items: " + (cartEntity.getCartItems() != null ? cartEntity.getCartItems().size() : null));

            return reservationService.convertCartToReservation(
                    converter.mapToCartModel(cartEntity),
                    cartEntity.getUserid(),
                    authorizationHeaderValue
            );
        } catch (ApiException e) {
            LOGGER.severe("Reservation API error: " + e.getMessage());
            throw new WebApplicationException(
                    Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                            .entity(unexpectedError)
                            .build()
            );
        }
    }

    /**
     * Sends the cart to Kafka.
     *
     * @param cart The cart to send.
     * @throws WebApplicationException if there is a JSON processing error.
     */
    private void sendCartToKafka(Cart cart) {
        try {
            kafkaService.publishCloudEvent(cart);
        } catch (JsonProcessingException e) {
            LOGGER.severe("Error while sending message to Kafka: " + e.getMessage());
            throw new WebApplicationException(
                    Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                            .entity(unexpectedError)
                            .build()
            );
        }
    }

    /**
     * Generates a Problem object for error handling.
     *
     * @param title      The title of the problem.
     * @param statusCode The HTTP status code.
     * @param details    Additional details about the problem.
     * @param instance   The instance URI of the problem.
     * @return A Problem object.
     */
    public Problem generateNewProblem(String title, Integer statusCode, String details, String instance) {
        Problem problem = new Problem();
        problem.setTitle(title);
        problem.setStatus(statusCode);
        problem.setDetail(details);
        problem.setInstance(instance);
        return problem;
    }

    // Problem objects for different error scenarios
    private final Problem badRequestCartEmptyOrInvalid = generateNewProblem(
            "Product is not available",
            Response.Status.BAD_REQUEST.getStatusCode(),
            "The cart is empty or contains invalid items.",
            "http://localhost:8083/"
    );

    private final Problem unauthorizedAccess = generateNewProblem(
            "Unauthorized access",
            Response.Status.UNAUTHORIZED.getStatusCode(),
            "Authorization header is missing or invalid.",
            "http://localhost:8083/"
    );

    private final Problem unexpectedError = generateNewProblem(
            "Unexpected error",
            Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(),
            "An unexpected error occurred during cart reservation.",
            "http://localhost:8083/"
    );

    private final Problem unauthorized = generateNewProblem(
            "No valid token",
            Response.Status.UNAUTHORIZED.getStatusCode(),
            "Provided token is not valid",
            "http://localhost:8084/"
    );
}
