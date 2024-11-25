package edu.hm.dako.ecommerce;

import edu.hm.dako.OrderServiceApi;
import edu.hm.dako.model.OrdersResponse;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.jose4j.jwt.JwtClaims;
import org.jose4j.jwt.MalformedClaimException;
import org.jose4j.jwt.consumer.InvalidJwtException;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.logging.Logger;

/**
 * This class implements the REST endpoints described in the
 * src/main/resources/order-openapi.yaml Open API specification.
 */
@ApplicationScoped
@Transactional
public class OrderService implements OrderServiceApi {
    private static final Logger LOGGER = Logger.getLogger(OrderService.class.getName());

    @Inject
    private DBService dbService;

    private boolean validateToken(final String authorizationHeaderValue) {
        LOGGER.info("Need to validate token " + authorizationHeaderValue);
        return true;
    }

    @Override
    public void cancelOrder(String orderId, String authorizationHeaderValue) {
        //todo
    }

    @Override
    public OrdersResponse getOrders(String authorizationHeaderValue) {

        validateToken(authorizationHeaderValue);
        OrdersResponse ordersResponse = new OrdersResponse();
        return ordersResponse;
    }

    public JwtClaims parseJwtToken(String authorizationHeaderValue) throws InvalidJwtException {
        String extractedToken = extractTokenFromAuthorizationHeaderValue(authorizationHeaderValue);
        String tokenInfo = new String(Base64.getUrlDecoder().decode(extractedToken.split("\\.")[1]),
                StandardCharsets.UTF_8);
        return JwtClaims.parse(tokenInfo);
    }

    public String extractTokenFromAuthorizationHeaderValue(String authorizationHeaderValue) {
        String extractedToken = authorizationHeaderValue;
        if (authorizationHeaderValue.startsWith("Bearer")) {
            extractedToken = authorizationHeaderValue.substring("Bearer ".length());
        }
        return extractedToken;
    }

    public String extractEmailFromJwt(String authorizationHeaderValue) throws InvalidJwtException, MalformedClaimException {
        // JWT parsen
        JwtClaims claims = parseJwtToken(authorizationHeaderValue);

        // E-Mail-Adresse aus den Claims extrahieren
        return (String) claims.getClaimValue("email");
    }
}
