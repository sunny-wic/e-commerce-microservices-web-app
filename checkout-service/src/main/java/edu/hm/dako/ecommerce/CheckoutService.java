package edu.hm.dako.ecommerce;

import com.fasterxml.jackson.core.JsonProcessingException;
import edu.hm.dako.CheckoutServiceApi;
import edu.hm.dako.model.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.logging.Level;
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

    private void validateToken(final String authorizationHeaderValue) {
        // ApiClient apiClient = new ApiClient();
        // apiClient.setBasePath("http://localhost:8081");
        // AuthenticationServiceApi authenticationServiceApi = new AuthenticationServiceApi(apiClient);

        LOGGER.info("Need to validate token " + authorizationHeaderValue);
        // extract token fromauthorizationHeaderValue
        //authenticationServiceApi.validate(token); -- once possible
    }

    @Override
    public void cancelOrder(String orderId, String authorizationHeaderValue) {

    }

    @Override
    public void cancelReservation(String reservationId, String authorizationHeaderValue) {

    }

    @Override
    public OrderResponse completeCheckout(CheckoutRequest checkoutRequest, String authorizationHeaderValue) {
        return null;
    }

    @Override
    public OrderResponse createOrder(OrderRequest orderRequest, String authorizationHeaderValue) {
        return null;
    }

    @Override
    public ReservationResponse createReservation(ReservationRequest reservationRequest, String authorizationHeaderValue) {
        return null;
    }


    @Override
    public OrderDetails getOrder(String orderId, String authorizationHeaderValue) {
        return null;
    }
}
