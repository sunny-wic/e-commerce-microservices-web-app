package edu.hm.dako.ecommerce;

import edu.hm.dako.ProductServiceApi;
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
            "Access Forbidden: Insufficient Permissions",
            Response.Status.FORBIDDEN.getStatusCode(),
            "Lacking the necessary permissions to operate",
            "http://localhost:8082/"
    );

    /**
     * Problem object for not found error.
     */
    private final Problem notFound = generateNewProblem(
            "Order not found",
            Response.Status.NOT_FOUND.getStatusCode(),
            "Resource could not be found",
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
     * Adds a new product in the database.
     *
     * @param product                  The product to be added.
     * @param authorizationHeaderValue The authorization token in the request header.
     */
    @Override
    public Product addProduct(final Product product, final String authorizationHeaderValue) {
        try {
            if (!validateToken(authorizationHeaderValue)) {
                LOGGER.warning("Unauthorized access attempt with token: " + authorizationHeaderValue);
                throw new WebApplicationException(unauthorized.getTitle(),
                        Response.status(unauthorized.getStatus()).entity(unauthorized).build());
            }

            LOGGER.info("Authorizing user by role.");
            LOGGER.info("User role: " + extractRoleFromJwt(authorizationHeaderValue));

            if (extractRoleFromJwt(authorizationHeaderValue) == 2) {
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
        if (!validateToken(authorizationHeaderValue)) {
            LOGGER.warning("Unauthorized access attempt with token: " + authorizationHeaderValue);
            throw new WebApplicationException(unauthorized.getTitle(),
                    Response.status(unauthorized.getStatus()).entity(unauthorized).build());
        }

        ReservationEntity reservationEntity = dbService.createReservation();
        reservation.setId(reservationEntity.getId());
        String reservationID = String.valueOf(reservationEntity.getId());

        for (int i = 0; i < reservation.getReservationItems().size(); i++) {
            Long prodID = reservation.getReservationItems().get(i).getProductId();
            int quantity = reservation.getReservationItems().get(i).getQuantity();
            LOGGER.info("Product ID: " + prodID);
            LOGGER.info("Quantity: " + quantity);
            LOGGER.info("Reservation ID = " + reservationID);

            if (!dbService.stockIsAvailable(prodID, quantity)) {
                dbService.abortReservation(reservationID);
                return null;
            }
            dbService.reserveProductsInDB(Long.valueOf(reservationID), String.valueOf(prodID), quantity);
        }

        reservationEntity.setStatus(reservation.getStatus());
        return reservation;//
         }

        // Generiere eine ID für die Reservierung
//        Long reservationId = dbService.createReservationId();
//
//        boolean allItemsReserved = true;
//
//        for (ReservationItem reservationItems : reservation.getReservationItems()) {
//            ProductEntity productEntity = dbService.getProductEntityById(reservationItems.getProductId());
//
//            if (productEntity == null) {
//                throw new WebApplicationException(notFound.getTitle(),
//                        Response.status(notFound.getStatus()).entity(notFound).build());
//            }
//
//            // Berechne den neuen reservierten Bestand nach der Reservierung
//            int newReservedStock = productEntity.getReservedStock() + reservationItems.getQuantity();
//
//            if (newReservedStock > productEntity.getAvailableStock()) {
//                allItemsReserved = false;
//                LOGGER.warning("Insufficient available stock for product: " + productEntity.getId());
//                break;
//            } else {
//                dbService.updateProductStock(productEntity, reservationItems.getQuantity());
//                LOGGER.info("Reservierte Mengen: " + productEntity.getReservedStock());
//                LOGGER.info("Verfügbares Lager: " + productEntity.getAvailableStock());
//            }
//        }
//
//        if (!allItemsReserved) {
//            throw new WebApplicationException(notFound.getTitle(),
//                    Response.status(notFound.getStatus()).entity(notFound).build());
//
//        } else {
//            ReservationEntity reservationEntity = new ReservationEntity();
//            reservationEntity.setId(reservationId);
//            reservationEntity.setReservationStatus(ReservationStatus.RESERVED);
//            reservationEntity.setReservationItems(reservation.getReservationItems());
//
//            dbService.saveReservation(reservationEntity);
//
//            reservation.setId(reservationId);
//            reservation.setStatus(ReservationStatus.RESERVED.toString());
//            return reservation;
//        }
//    }

    /**
     * Confirms a reservation by changing its status and updates its stock.
     *
     * @param id                       The ID of the reservation to be confirmed.
     * @param body                     The updated status for the reservation.
     * @param authorizationHeaderValue The authorization token in the request header.
     * @return The updated reservation.
     */
    @Override
    public Reservation confirmReservation(final String id, final String body,
                                          final String authorizationHeaderValue) {
        if (!validateToken(authorizationHeaderValue)) {
            LOGGER.warning("Unauthorized access attempt with token: " + authorizationHeaderValue);
            throw new WebApplicationException(unauthorized.getTitle(),
                    Response.status(unauthorized.getStatus()).entity(unauthorized).build());
        }

        ReservationEntity updatedEntity = null;

        for (ReservationEntity entity : dbService.getAllReservationsFromDB()) {

            if (Objects.equals(String.valueOf(entity.getId()), id)) {
                LOGGER.info("Current status of Reservation: " + entity.getReservationStatus());
                entity.setReservationStatus(ReservationStatus.CONFIRMED);
                updatedEntity = entity;
                LOGGER.info("New status of Reservation: " + entity.getReservationStatus());
                dbService.releaseReservation(id);
                break;
            }
        }

        if (updatedEntity == null) {
            throw new WebApplicationException(notFound.getTitle(),
                    Response.status(notFound.getStatus()).entity(notFound).build());
        }

        return convertEntityToReservation(updatedEntity);
    }

    /**
     * Deletes a reservation by ID.
     *
     * @param id                       The ID of the reservation to be deleted.
     * @param deleteReservationRequest The request containing additional information for deletion.
     * @param authorizationHeaderValue The authorization token in the request header.
     */
    @Override
    public void deleteReservation(final String id, final DeleteReservationRequest deleteReservationRequest,
                                  final String authorizationHeaderValue) {
        if (!validateToken(authorizationHeaderValue)) {
            LOGGER.warning("Unauthorized access attempt with token: " + authorizationHeaderValue);
            throw new WebApplicationException(unauthorized.getTitle(),
                    Response.status(unauthorized.getStatus()).entity(unauthorized).build());
        }
        LOGGER.info("Number of reservations before deletion: " + dbService.getAllReservationsFromDB().size());
        boolean reservationFound = false;
        for (ReservationEntity entity : dbService.getAllReservationsFromDB()) {

            if (Objects.equals(String.valueOf(entity.getId()), id)) {
                reservationFound = true;
                dbService.getItemsBack(id);
                dbService.abortReservation(id);
                dbService.removeReservationWithID(Long.valueOf(id));
            }
        }
        if (!reservationFound) {
            throw new WebApplicationException(notFound.getTitle(),
                    Response.status(notFound.getStatus()).entity(notFound).build());
        }
        LOGGER.info("Number of reservations after deletion: " + dbService.getAllReservationsFromDB().size());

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
     * Converts a ReservationEntity to a Reservation object.
     *
     * @param entity The ReservationEntity to be converted.
     * @return The converted Reservation object.
     */
    private Reservation convertEntityToReservation(final ReservationEntity entity) {
        Reservation reservation = new Reservation();
        reservation.setId(entity.getId());
        reservation.setStatus(entity.getStatus());
        return reservation;
    }

    /**
     * Validates the JWT token in the request header.
     *
     * @param authorizationHeaderValue The authorization token in the request header.
     * @return
     */
    private boolean validateToken(final String authorizationHeaderValue) {
//        ApiClient apiClient = new ApiClient();
//        apiClient.setBasePath("http://localhost:8081");
//        AuthenticationServiceApi authenticationServiceApi = new AuthenticationServiceApi(apiClient);
//
//        LOGGER.info("Need to validate token " + authorizationHeaderValue);
//        String token = extractTokenFromAuthorizationHeaderValue(authorizationHeaderValue);
//        authenticationServiceApi.validate(token); -- once possible
        return true;
    }

    /**
     * Extracts Role number for the Admin right in the operation addProducts.
     *
     * @param authorizationHeaderValue
     * @return role of User
     * @throws InvalidJwtException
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
}
