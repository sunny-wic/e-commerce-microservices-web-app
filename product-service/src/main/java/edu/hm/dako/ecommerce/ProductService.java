package edu.hm.dako.ecommerce;

import edu.hm.dako.ProductServiceApi;
import edu.hm.dako.model.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.logging.Logger;

/**
 * This class implements the REST endpoints described in the
 * src/main/resources/product-openapi.yaml Open API specification.
 */
@ApplicationScoped
@Transactional
public class ProductService implements ProductServiceApi {

    private static final Logger LOGGER = Logger.getLogger(ProductService.class.getName());

    @Inject
    private DBService dbService;

    private void validateToken(final String authorizationHeaderValue) {
        LOGGER.info("Trying to validate token " + authorizationHeaderValue);

        /*ApiClient apiClient = new ApiClient();
        apiClient.setBasePath("http://localhost:8081");

        AuthenticationServiceApi authenticationServiceApi = new AuthenticationServiceApi(apiClient);*/

        // extract token fromauthorizationHeaderValue
        // authenticationServiceApi.validate(token); -- once possible
    }

    @Override
    public ProductLists getProducts(String authorizationHeaderValue) {
        return null;
    }

    @Override
    public void reserveProduct(Reservations reservations, String authorizationHeaderValue) {

    }

    @Override
    public void addProduct(Products addProduct, String authorizationHeaderValue) {

    }

    @Override
    public void cancelReservation(String id, CancelReservationRequest cancelReservationRequest, String authorizationHeaderValue) {

    }

    @Override
    public Reservations confirmReservations(String id, ConfirmReservationsRequest confirmReservationsRequest, String authorizationHeaderValue) {
        return null;
    }

}
