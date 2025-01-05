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
        LOGGER.info("starts to validate the cart");
        validateCart(cart);
        LOGGER.info("1");
        LOGGER.info("Cart validation successful");

        // validates token
        LOGGER.info("starting to validate the Token");
        tokenValidation.validateToken(authorizationHeaderValue);
        LOGGER.info("2");
        LOGGER.info("Token Validation successful");

        // Validate the authorization token and extract user ID
        LOGGER.info("starting to validate the cart");
        String userId = validateAndExtractUserId(authorizationHeaderValue);
        LOGGER.info("Validation of uthorization token and extract user ID successful");

        // Prepare and store the cart entity in the database
        LOGGER.info("Starting to prepare and store the cart in the database");
        CartEntity savedCart = prepareAndStoreCart(cart, userId);
        LOGGER.info("CartEntity: " + savedCart.getId());
        LOGGER.info("User Id: " + savedCart.getUserid());
        LOGGER.info("User E-Mail: " + savedCart.getUserEmail());
        LOGGER.info("Reservation Id: " + savedCart.getReservationId());
        LOGGER.info("1.CartItemEntity: ");
        LOGGER.info("Product id " + savedCart.getCartItems().getFirst().getProductId());
        LOGGER.info("Product Price: " + savedCart.getCartItems().getFirst().getPrice());
        LOGGER.info("Product Amount: " + savedCart.getCartItems().getFirst().getAmount());
        LOGGER.info("Product Name: " + savedCart.getCartItems().getFirst().getName());
        LOGGER.info("Product Type: " + savedCart.getCartItems().getFirst().getProductType());
        LOGGER.info("Product Desc: " + savedCart.getCartItems().getFirst().getShortDescription());

        if (savedCart.getCartItems().size() > 1) {
            LOGGER.info("2.CartItemEntity: ");
            LOGGER.info("Product id " + savedCart.getCartItems().get(1).getProductId());
            LOGGER.info("Product Price: " + savedCart.getCartItems().get(1).getPrice());
            LOGGER.info("Product Amount: " + savedCart.getCartItems().get(1).getAmount());
            LOGGER.info("Product Name: " + savedCart.getCartItems().get(1).getName());
            LOGGER.info("Product Type: " + savedCart.getCartItems().get(1).getProductType());
            LOGGER.info("Product Desc: " + savedCart.getCartItems().get(1).getShortDescription());

        }

        LOGGER.info("Preparation and store the cart in the database successful");

        // Process reservation for the cart
        LOGGER.info("starts to reservation process");
        Cart cartWithReservationId = processReservation(savedCart, authorizationHeaderValue);
        LOGGER.info("Reservation process successful");

        // Send the cart with reservation to Kafka
        LOGGER.info("starts to send cart to Order Service");
        sendCartToKafka(cartWithReservationId);
        LOGGER.info("Sending to Order Service successful");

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

            Cart cart = converter.mapToCartModel(cartEntity);
            LOGGER.info("Cart id: " + cart.getCartId());
            LOGGER.info("User Id : " + cart.getUserId());
            LOGGER.info("User E-Mail: " + cart.getUserEmail());
            LOGGER.info("Reservation Id: " + cart.getReservationId());
            LOGGER.info("1. CartItemEntity ID : " + cart.getCartItems().getFirst().getId());
            LOGGER.info("Product Id: " + cart.getCartItems().getFirst().getProductId());
            LOGGER.info("Product Price: " + cart.getCartItems().getFirst().getPrice());
            LOGGER.info("Product Amount: " + cart.getCartItems().getFirst().getAmount());
            LOGGER.info("Product Name: " + cart.getCartItems().getFirst().getName());
            LOGGER.info("Product Type: " + cart.getCartItems().getFirst().getProductType());
            LOGGER.info("Product Desc: " + cart.getCartItems().getFirst().getShortDescription());

            if (cart.getCartItems().size() > 1) {
                LOGGER.info("2.CartItemEntity ID : " + cart.getCartItems().get(1).getId());
                LOGGER.info("Product Id: " + cart.getCartItems().get(1).getProductId());
                LOGGER.info("Product Price: " + cart.getCartItems().get(1).getPrice());
                LOGGER.info("Product Amount: " + cart.getCartItems().get(1).getAmount());
                LOGGER.info("Product Name: " + cart.getCartItems().get(1).getName());
                LOGGER.info("Product Type: " + cart.getCartItems().get(1).getProductType());
                LOGGER.info("Product Desc: " + cart.getCartItems().get(1).getShortDescription());
            }

            return reservationService.convertCartToReservation(cart, cartEntity.getUserid(), authorizationHeaderValue);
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
    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public void sendCartToKafka(Cart cart) {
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
