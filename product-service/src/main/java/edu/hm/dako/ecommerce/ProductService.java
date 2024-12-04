package edu.hm.dako.ecommerce;

import edu.hm.dako.ProductServiceApi;
import edu.hm.dako.model.DeleteReservationRequest;
import edu.hm.dako.model.Product;
import edu.hm.dako.model.ProductList;
import edu.hm.dako.model.Reservation;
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
            validateToken(authorizationHeaderValue);
            LOGGER.info("Authorizing user by role.");
            LOGGER.info("User role: " + extractRoleFromJwt(authorizationHeaderValue));

            if (extractRoleFromJwt(authorizationHeaderValue) == 2) {
                ProductEntity productEntity = dbService.createEntity(product);
                LOGGER.info(String.valueOf(convertToProduct(productEntity)));
                return convertToProduct(productEntity);
            }
            else  {
                throw new WebApplicationException("Unauthorised but has no permission", Response.Status.FORBIDDEN);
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
            throw new WebApplicationException("Unauthorized - Invalid token", Response.Status.UNAUTHORIZED);
        }

        ReservationEntity reservationEntity = dbService.createReservation();
        reservation.setId(String.valueOf(reservationEntity.getId()));
        String reservationID = String.valueOf(reservationEntity.getId());

        for (int i = 0; i < reservation.getReservationItems().size(); i++) {
            String prodID = reservation.getReservationItems().get(i).getProductId();
            int quantity = reservation.getReservationItems().get(i).getQuantity();
            LOGGER.info("Product ID: " + prodID);
            LOGGER.info("Quantity: " + quantity);
            LOGGER.info("Reservation ID = " + reservationID);

            if (!dbService.stockIsAvailable(prodID, quantity)) {
                dbService.abortReservation(reservationID);
                return null;
            }
            dbService.reserveProductsInDB(reservationID, prodID, quantity);
        }

        reservationEntity.setStatus(reservation.getStatus());
        return reservation;
    }

    /**
     * Confirms a reservation by changing its status and updates its stock.
     *
     * @param id                       The ID of the reservation to be confirmed.
     * @param body                     The updated status for the reservation.
     * @param authorizationHeaderValue The authorization token in the request header.
     * @return The updated reservation.
     */
    @Override
    public Reservation confirmReservation(final String id, final String body, final String authorizationHeaderValue) {
        if (!validateToken(authorizationHeaderValue)) {
            throw new WebApplicationException("Unauthorized - Invalid token", Response.Status.UNAUTHORIZED);
        }
        ReservationEntity updatedEntity = null;

        for (ReservationEntity entity : dbService.getAllReservationsFromDB()) {

            if (Objects.equals(String.valueOf(entity.getId()), id)) {
                LOGGER.info("Current status of Reservation: " + entity.getStatus());
                entity.setStatus(body);
                updatedEntity = entity;
                LOGGER.info("New status of Reservation: " + entity.getStatus());

                if (Objects.equals(body, "Confirmed")) {
                    dbService.releaseReservation(id);
                }
                break;
            }
        }

        if (updatedEntity == null) {
            throw new WebApplicationException("Reservation not found.", Response.Status.NOT_FOUND);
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
            throw new WebApplicationException("Unauthorized - Invalid token", Response.Status.UNAUTHORIZED);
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
            throw new WebApplicationException("Reservation not found.", Response.Status.NOT_FOUND);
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
            convertedProduct.setId(String.valueOf(entity.getId()));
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
        if (entity.getStock() != null) {
            convertedProduct.setStock(entity.getStock());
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
        reservation.setId(String.valueOf(entity.getId()));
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
        // ApiClient apiClient = new ApiClient();
        // apiClient.setBasePath("http://localhost:8081");
        // AuthenticationServiceApi authenticationServiceApi = new AuthenticationServiceApi(apiClient);

        LOGGER.info("Need to validate token " + authorizationHeaderValue);
        // extract token fromauthorizationHeaderValue
        //authenticationServiceApi.validate(token); -- once possible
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
