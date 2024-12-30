package edu.hm.dako.ecommerce;

import edu.hm.dako.ApiClient;
import edu.hm.dako.ApiException;
import edu.hm.dako.ProductServiceApi;
import edu.hm.dako.authentication.AuthenticationServiceApi;
import edu.hm.dako.model.*;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.jose4j.jwt.JwtClaims;
import org.jose4j.jwt.consumer.InvalidJwtException;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Objects;
import java.util.logging.Logger;

/**
 * Service implementation for the Product API.
 */
@Transactional
public class ProductService implements ProductServiceApi {

    static final Logger LOGGER = Logger.getLogger(ProductService.class.getName());

    /**
     * Problem object for unauthorized access.
     */
    private final Problem unauthorized = generateNewProblem(
            "No valid token",
            Response.Status.UNAUTHORIZED.getStatusCode(),
            "Provided token is not valid",
            "http://localhost:8082/"
    );

    /**
     * Problem object for forbidden access.
     */
    private final Problem forbidden = generateNewProblem(
            "Access Forbidden: User is not authorized",
            Response.Status.FORBIDDEN.getStatusCode(),
            "Lacking the necessary permissions to operate",
            "http://localhost:8082/"
    );

    /**
     * Problem object for not found error.
     */
    private final Problem notFound = generateNewProblem(
            "Reservation is not found",
            Response.Status.NOT_FOUND.getStatusCode(),
            "Resource could not be found",
            "http://localhost:8082/"
    );

    /**
     * Problem object for conflicts.
     */
    private final Problem conflictProblem = generateNewProblem(
            "Reservation Already Confirmed",
            Response.Status.CONFLICT.getStatusCode(),
            "The reservation is already confirmed and cannot be confirmed again.",
            "http://localhost:8082/"
    );

    /**
     * Generates a new {@link Problem} object with the provided details.
     * This method creates and returns a new instance of the {@link Problem} class,
     * which represents an error or problem that occurred, typically used for API error handling.
     * The problem includes a title, status code, details about the issue, and an instance identifier
     * to give more context to the specific occurrence of the problem.
     *
     * @param title      the title of the problem, usually a brief description of the issue.
     * @param statusCode the HTTP status code representing the error (e.g., 400 for bad request).
     * @param details    detailed information about the problem, typically used to describe the error.
     * @param instance   a unique identifier for the instance of the problem (usually the URL or resource causing the issue).
     * @return a new {@link Problem} object populated with the provided information.
     */
    public Problem generateNewProblem(String title, Integer statusCode, String details, String instance) {
        Problem problem = new Problem();
        problem.setTitle(title);
        problem.setStatus(statusCode);
        problem.setDetail(details);
        problem.setInstance(instance);
        return problem;
    }

    @Inject
    private DBService dbService;

    /**
     * Retrieves a list of all products.
     *
     * @param authorizationHeaderValue The authorization token in the request header.
     * @return A ProductList containing the list of products.
     */
    @Override
    public ProductList getProducts(final String authorizationHeaderValue) {
        ProductList productList = new ProductList();
        List<Product> products = new ArrayList<>();

        products.addAll(createTestProducts());

        if (!dbService.getAllProductsFromDB().isEmpty()) {
            for (ProductEntity dbProduct : dbService.getAllProductsFromDB()) {
                Product convertedProduct = convertToProduct(dbProduct);
                products.add(convertedProduct);
            }
        }
        productList.setProducts(products);
        return productList;
    }

    /**
     * This method generates and returns a list of three predefined test products.
     *
     * @return A list of objects representing the test products.
     */
    private List<Product> createTestProducts() {
        List<Product> testProducts = new ArrayList<>();

        ProductEntity productEntity1 = new ProductEntity();
        productEntity1.setId(1L);
        productEntity1.setName("Test Product 1");
        productEntity1.setPrice(19.99);
        productEntity1.setShortDescription("Short description of Test Product 1");
        productEntity1.setDescription("Detailed description of Test Product 1");
        productEntity1.setAvailableStock(100);

        ProductEntity productEntity2 = new ProductEntity();
        productEntity2.setId(2L);
        productEntity2.setName("Test Product 2");
        productEntity2.setPrice(29.99);
        productEntity2.setShortDescription("Short description of Test Product 2");
        productEntity2.setDescription("Detailed description of Test Product 2");
        productEntity2.setAvailableStock(200);

        ProductEntity productEntity3 = new ProductEntity();
        productEntity3.setId(3L);
        productEntity3.setName("Test Product 3");
        productEntity3.setPrice(39.99);
        productEntity3.setShortDescription("Short description of Test Product 3");
        productEntity3.setDescription("Detailed description of Test Product 3");
        productEntity3.setAvailableStock(300);

        testProducts.add(convertToProduct(productEntity1));
        dbService.createEntity(convertToProduct(productEntity1));
        testProducts.add(convertToProduct(productEntity2));
        dbService.createEntity(convertToProduct(productEntity2));
        testProducts.add(convertToProduct(productEntity3));
        dbService.createEntity(convertToProduct(productEntity3));

        return testProducts;
    }

    /**
     * Adds a new product in the database.
     *
     * @param product                  The product to be added.
     * @param authorizationHeaderValue The authorization token in the request header.
     */
    @Override
    public Product addProduct(final Product product, final String authorizationHeaderValue) {
        try {
            validateToken(authorizationHeaderValue);

            LOGGER.info("Authorizing user by role.");
            LOGGER.info("User role: " + extractRoleFromJwt(authorizationHeaderValue));

            if (extractRoleFromJwt(authorizationHeaderValue) == 0) {
                ProductEntity productEntity = dbService.createEntity(product);
                LOGGER.info(String.valueOf(convertToProduct(productEntity)));
                return convertToProduct(productEntity);
            } else {
                throw new WebApplicationException(forbidden.getTitle(),
                        Response.status(forbidden.getStatus()).entity(forbidden).build());
            }
        } catch (InvalidJwtException e) {
            throw new WebApplicationException("Unauthorized - Invalid token", Response.Status.UNAUTHORIZED);
        }
    }

    /**
     * Reserves specified items and checks availability.
     *
     * @param reservation              The reservation details.
     * @param authorizationHeaderValue The authorization token in the request header.
     * @return The Reservation object.
     */
    @Override
    public Reservation reserveProduct(final Reservation reservation, final String authorizationHeaderValue) {

        validateToken(authorizationHeaderValue);
        String userId = validateAndExtractUserId(authorizationHeaderValue);
        LOGGER.info("UserId " + userId + " extracted from token");

        ReservationEntity reservationEntity = new ReservationEntity();
        reservationEntity.setId(reservation.getId());
        reservationEntity.setUserId(userId);
        dbService.saveReservation(reservationEntity);
        Long reservID = reservationEntity.getId();

        for (ReservationItem reservationItem : reservation.getReservationItems()) {
            Long prodID = reservationItem.getProductId();
            int quantity = reservationItem.getQuantity();
            LOGGER.info("Product ID: " + prodID);
            LOGGER.info("Quantity: " + quantity);
            LOGGER.info("Reservation ID = " + reservID);

            if (!dbService.stockIsAvailable(prodID, quantity)) {
                dbService.restoreStock(reservID);
                dbService.removeReservationWithID(reservID);
                LOGGER.severe("Reservation failed. Aborting Reservation ID: " + reservID);
                reservation.setReservationsStatus(Reservation.ReservationsStatusEnum.CANCELED);
                return reservation;
            } else {
                dbService.reserveProductsInDB(reservID, prodID, quantity);
                LOGGER.info("Start persisting reservation with the ID: " + reservID);
            }
        }
        reservation.setId(reservationEntity.getId());
        reservationEntity.setReservationStatus(Reservation.ReservationsStatusEnum.RESERVED);
        reservation.setReservationsStatus(reservationEntity.getReservationStatus());

        LOGGER.info(String.valueOf(reservation.getId()));
        return reservation;
    }

    /**
     * Confirms a reservation by changing its status and updates its stock.
     *
     * @param id                       The ID of the reservation to be confirmed.
     * @param authorizationHeaderValue The authorization token in the request header.
     * @return The updated status of the reservation.
     */
    @Override
    public ConfirmReservation201Response confirmReservation(final Long id, final String authorizationHeaderValue) {

        validateToken(authorizationHeaderValue);
        String userId = validateAndExtractUserId(authorizationHeaderValue);
        LOGGER.info("UserId " + userId + " extracted from token");
        LOGGER.info("Find ReservationID " + id + " in the database");

        ReservationEntity reservationEntity = dbService.getReservationById(id);

        if (reservationEntity == null) {
            throw new WebApplicationException(notFound.getTitle(),
                    Response.status(notFound.getStatus()).entity(notFound).build());
        }

        if (!Objects.equals(reservationEntity.getUserId(), userId)) {
            throw new WebApplicationException(forbidden.getTitle(),
                    Response.status(forbidden.getStatus()).entity(forbidden).build());
        }

        if (reservationEntity.getReservationStatus() == Reservation.ReservationsStatusEnum.CONFIRMED) {
            LOGGER.severe("Reservation is already CONFIRMED, ");
            throw new WebApplicationException(conflictProblem.getTitle(),
                    Response.status(conflictProblem.getStatus()).entity(conflictProblem).build());
        } else {
            reservationEntity.setReservationStatus(Reservation.ReservationsStatusEnum.CONFIRMED);
            LOGGER.info("New status of Reservation: " + reservationEntity.getReservationStatus());
            ConfirmReservation201Response response = new ConfirmReservation201Response();
            response.setReservationsStatus(ConfirmReservation201Response.ReservationsStatusEnum.CONFIRMED);
            return response;
        }
    }

    /**
     * Deletes a reservation by ID.
     *
     * @param id                       The ID of the reservation to be deleted.
     * @param authorizationHeaderValue The authorization token in the request header.
     * @return The updated status of the reservation.
     */
    @Override
    public DeleteReservation201Response deleteReservation(final Long id, final String authorizationHeaderValue) {

        validateToken(authorizationHeaderValue);
        String userId = validateAndExtractUserId(authorizationHeaderValue);
        LOGGER.info("UserId " + userId + " extracted from token");
        LOGGER.info("Number of reservations before deletion: " + dbService.getAllReservationsFromDB().size());

        ReservationEntity reservationEntity = dbService.getReservationById(id);

        if (reservationEntity == null) {
            throw new WebApplicationException(notFound.getTitle(),
                    Response.status(notFound.getStatus()).entity(notFound).build());
        }

        if (!Objects.equals(reservationEntity.getUserId(), userId)) {
            throw new WebApplicationException(forbidden.getTitle(),
                    Response.status(forbidden.getStatus()).entity(forbidden).build());
        } else {
            dbService.restoreStock(id); // ReservationProductItems freigeben
            dbService.removeReservationWithID(id);

            LOGGER.info("Successfully deleted reservation with ID: " + id);
            LOGGER.info("Number of reservations after deletion: " + dbService.getAllReservationsFromDB().size());

            DeleteReservation201Response response = new DeleteReservation201Response();
            response.setReservationsStatus(DeleteReservation201Response.ReservationsStatusEnum.CANCELED);
            return response;
        }
    }

    /**
     * Converts a ProductEntity to a Product object.
     *
     * @param entity The ProductEntity to be converted.
     * @return The converted Product object.
     */
    private Product convertToProduct(final ProductEntity entity) {
        Product convertedProduct = new Product();
        if (entity.getId() != null) {
            convertedProduct.setId(entity.getId());
        }
        if (entity.getName() != null) {
            convertedProduct.setName(entity.getName());
        }
        if (entity.getPrice() != null) {
            convertedProduct.setPrice(entity.getPrice());
        }
        if (entity.getShortDescription() != null) {
            convertedProduct.setShortDescription(entity.getShortDescription());
        }
        if (entity.getDescription() != null) {
            convertedProduct.setDescription(entity.getDescription());
        }
        if (entity.getAvailableStock() != null) {
            convertedProduct.setStock(entity.getAvailableStock());
        }

        return convertedProduct;
    }

    /**
     * Validates the JWT token in the request header.
     *
     * @param authorizationHeaderValue The authorization token in the request header.
     */
    private void validateToken(final String authorizationHeaderValue) {

        LOGGER.info("Validate token " + authorizationHeaderValue);
        ApiClient apiClient = new ApiClient();
        apiClient.addDefaultHeader("Authorization", authorizationHeaderValue);
        apiClient.setBasePath("http://localhost:8081");
        AuthenticationServiceApi authenticationServiceApi = new AuthenticationServiceApi(apiClient);

        try {
            authenticationServiceApi.validateToken();
        } catch (ApiException e) {
            LOGGER.info("Token Validation failed" + e.getMessage());
            throw new WebApplicationException(unauthorized.getTitle(),
                    Response.status(unauthorized.getStatus()).entity(unauthorized).build());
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
            LOGGER.warning("Unauthorized access attempt with token: " + authorizationHeaderValue);
            throw new WebApplicationException(unauthorized.getTitle(),
                    Response.status(unauthorized.getStatus()).entity(unauthorized).build());
        }
        try {
            return extractEmailFromJwt(authorizationHeaderValue);
        } catch (Exception e) {
            throw new WebApplicationException(forbidden.getTitle(),
                    Response.status(forbidden.getStatus()).entity(forbidden).build());
        }
    }

    /**
     * Extracts Role number for the Admin right in the operation addProducts.
     *
     * @param authorizationHeaderValue The authorization token.
     * @return role of User
     */
    public int extractRoleFromJwt(final String authorizationHeaderValue) throws
            InvalidJwtException {
        // JWT parsen
        JwtClaims claims = parseJwtToken(authorizationHeaderValue);

        // Rolle aus den Claims extrahieren
        Object roleClaim = claims.getClaimValue("access_level");

        if (roleClaim == null) {
            throw new WebApplicationException("Access level not found in token", Response.Status.UNAUTHORIZED);
        }

        // Rolle in Integer umwandeln und zurückgeben
        return Integer.parseInt(roleClaim.toString());
    }

    /**
     * Parses the JWT token from the provided authorization header value and returns the claims.
     * This method extracts the JWT token from the authorization header, decodes the payload
     * (the middle part of the JWT), and parses it into a {@link JwtClaims} object.
     *
     * @param authorizationHeaderValue the value of the "Authorization" header, which includes the JWT token.
     *                                 This value is expected to start with "Bearer " followed by the token.
     * @return {@link JwtClaims} the claims parsed from the JWT token.
     * @throws InvalidJwtException if the token is invalid or cannot be parsed.
     */
    public JwtClaims parseJwtToken(final String authorizationHeaderValue) throws InvalidJwtException {
        String extractedToken = extractTokenFromAuthorizationHeaderValue(authorizationHeaderValue);
        String tokenInfo = new String(Base64.getUrlDecoder().decode(extractedToken.split("\\.")[1]),
                StandardCharsets.UTF_8);
        return JwtClaims.parse(tokenInfo);
    }

    /**
     * Extracts the JWT token from the "Authorization" header value.
     * The method expects the authorization header to be in the form "Bearer".
     * It strips the "Bearer " prefix and returns the token part.
     *
     * @param authorizationHeaderValue the value of the "Authorization" header, which contains the token prefixed by "Bearer ".
     * @return the extracted JWT token as a {@link String}.
     */
    public String extractTokenFromAuthorizationHeaderValue(final String authorizationHeaderValue) {
        String extractedToken = authorizationHeaderValue;
        if (authorizationHeaderValue.startsWith("Bearer")) {
            extractedToken = authorizationHeaderValue.substring("Bearer ".length());
        }
        return extractedToken;
    }

    /**
     * Extracts the email (UPN) from the JWT token.
     *
     * @param authorizationHeaderValue the authorization header value containing the token
     * @return the extracted email
     * @throws WebApplicationException if the token is invalid
     */
    public String extractEmailFromJwt(String authorizationHeaderValue) {
        JwtClaims claims;
        try {
            claims = parseJwtToken(authorizationHeaderValue);
        } catch (InvalidJwtException e) {
            throw new WebApplicationException(e, Response.status(401).build());
        }
        return (String) claims.getClaimValue("upn");
    }
}
