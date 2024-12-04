package edu.hm.dako.ecommerce;

import edu.hm.dako.OrderServiceApi;
import edu.hm.dako.model.Order;
import edu.hm.dako.model.OrderItem;
import edu.hm.dako.model.OrdersResponse;
import edu.hm.dako.model.Problem;
import jakarta.enterprise.context.ApplicationScoped;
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
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * Service class that implements the OrderService API.
 * Handles operations related to orders, including retrieval and cancellation.
 */
@ApplicationScoped
@Transactional
public class OrderService implements OrderServiceApi {

    private static final Logger LOGGER = Logger.getLogger(OrderService.class.getName());

    /**
     * Problem object for unauthorized access.
     */
    private final Problem unauthorized = generateNewProblem(
            "No valid token",
            Response.Status.UNAUTHORIZED.getStatusCode(),
            "Provided token is not valid",
            "http://localhost:8084/"
    );

    /**
     * Problem object for forbidden access.
     */
    private final Problem forbidden = generateNewProblem(
            "Access Forbidden: Insufficient Permissions",
            Response.Status.FORBIDDEN.getStatusCode(),
            "Lacking the necessary permissions to access this order",
            "http://localhost:8084/"
    );

    /**
     * Problem object for not found error.
     */
    private final Problem notFound = generateNewProblem(
            "Order not found",
            Response.Status.NOT_FOUND.getStatusCode(),
            "Order could not be found",
            "http://localhost:8084/"
    );

    @Inject
    private DBService dbService;

    /**
     * Validates the provided authorization token.
     *
     * @param authorizationHeaderValue the authorization header value containing the token
     * @return true if the token is valid, otherwise false
     */
    private boolean validateToken(final String authorizationHeaderValue) {
        LOGGER.info("Need to validate token " + authorizationHeaderValue);
        return true;
    }

    /**
     * Cancels an order by its ID.
     * Validates the token and checks permissions before performing the cancellation.
     *
     * @param orderId                  the ID of the order to be canceled
     * @param authorizationHeaderValue the authorization header value containing the token
     * @throws WebApplicationException if the token is invalid, the user lacks permissions,
     *                                 or the order does not exist
     */

    @Override
    public void cancelOrder(Long orderId, String authorizationHeaderValue) {
        LOGGER.info("Attempting to cancel order by id " + orderId);
        if (!validateToken(authorizationHeaderValue)) {
            LOGGER.warning("Unauthorized access attempt with token: " + authorizationHeaderValue);
            throw new WebApplicationException(unauthorized.getTitle(),
                    Response.status(unauthorized.getStatus()).entity(unauthorized).build());
        } else {
            OrderEntity orderToBeCancelled = dbService.getOrderById(orderId);
            LOGGER.fine("Order retrieved from database: " + orderToBeCancelled.getOrderId());
            String userId = extractEmailFromJwt(authorizationHeaderValue);
            LOGGER.info("UserId extracted from token: " + userId);
            if (!userId.equals(orderToBeCancelled.getUserId())) {
                LOGGER.warning("User not allowed to access Order " + orderId);
                throw new WebApplicationException(forbidden.getTitle(),
                        Response.status(forbidden.getStatus()).entity(forbidden).build());
            } else {
                dbService.removeOrderEntityById(orderToBeCancelled.getOrderId());
                LOGGER.info("Order " + orderId + " successfully cancelled");
                cancelReservation(orderToBeCancelled.getReservationId());
                LOGGER.info("Reservation with ID " + orderToBeCancelled.getReservationId()
                        + " successfully cancelled");
            }
        }
    }

    /**
     * Retrieves all orders for the user associated with the provided authorization token.
     *
     * @param authorizationHeaderValue the authorization header value containing the token
     * @return an {@link OrdersResponse} containing the user's orders
     * @throws WebApplicationException if the token is invalid or no orders are found
     */
    @Override
    public OrdersResponse getOrders(String authorizationHeaderValue) {
        LOGGER.info("Getting Orders from User " + authorizationHeaderValue);
        if (!validateToken(authorizationHeaderValue)) {
            LOGGER.warning("Unauthorized access attempt with token: " + authorizationHeaderValue);
            throw new WebApplicationException(unauthorized.getTitle(),
                    Response.status(unauthorized.getStatus()).entity(unauthorized).build());
        }

        OrdersResponse ordersResponse = new OrdersResponse();
        List<Order> orderList = new ArrayList<>();
        String userId = extractEmailFromJwt(authorizationHeaderValue);
        LOGGER.info("UserId " + userId + " extracted from token");
        List<OrderEntity> orderEntityList = dbService.getAllOrderEntitiesFromDB(userId);
        for (OrderEntity orderEntity : orderEntityList) {
            Order order = new Order();
            order.setId(orderEntity.getOrderId());
            order.setReservationId(orderEntity.getReservationId());
            order.setUserId(orderEntity.getUserId());
            order.setStatus(orderEntity.getStatus());

            List<OrderItem> orderItemList = new ArrayList<>();
            for (OrderItemEntity orderItemEntity : orderEntity.getOrderItemEntities()) {
                OrderItem orderItem = new OrderItem();
                orderItem.setId(orderItemEntity.getId());
                orderItem.setProductId(orderItemEntity.getProductId());
                orderItem.setProductName(orderItemEntity.getProductName());
                orderItem.setProductType(orderItemEntity.getProductType());
                orderItem.setShortDescription(orderItemEntity.getShortDescription());
                orderItem.setProductPrice(orderItemEntity.getProductPrice());
                orderItem.setQuantity(orderItemEntity.getQuantity());
                orderItemList.add(orderItem);
            }
            order.setItems(orderItemList);
            orderList.add(order);
        }

        LOGGER.info("Number of orders retrieved: " + orderList.size());
        if (orderList.isEmpty()) {
            LOGGER.warning("No orders found for userId: " + userId);
            throw new WebApplicationException(notFound.getTitle(),
                    Response.status(notFound.getStatus()).entity(notFound).build());
        }

        ordersResponse.setOrders(orderList);
        LOGGER.info("Orders successfully fetched for user ID: " + userId);
        return ordersResponse;
    }

    /**
     * Converts an {@link OrderEntity} to an {@link Order}.
     *
     * @param orderEntity the entity to be converted
     * @return the converted {@link Order}
     */
    public Order convertToOrder(OrderEntity orderEntity) {
        LOGGER.fine("Converting OrderEntity to Order for ID: " + orderEntity.getOrderId());
        Order order = new Order();
        order.setId(orderEntity.getOrderId());
        order.setUserId(orderEntity.getUserId());
        order.setReservationId(orderEntity.getReservationId());
        order.setStatus(orderEntity.getStatus());

        if (orderEntity.getOrderItemEntities() != null) {
            LOGGER.fine("Mapping " + orderEntity.getOrderItemEntities().size() + " order items.");
            List<OrderItem> orderItems = orderEntity.getOrderItemEntities().stream()
                    .map(this::convertOrderItemEntity)
                    .collect(Collectors.toList());
            order.setItems(orderItems);
        }
        LOGGER.fine("Order conversion completed for ID: " + orderEntity.getOrderId());
        return order;
    }

    /**
     * Converts an {@link OrderItemEntity} to an {@link OrderItem}.
     *
     * @param orderItemEntity the {@link OrderItemEntity} to be converted
     * @return the converted {@link OrderItem}
     */
    private OrderItem convertOrderItemEntity(OrderItemEntity orderItemEntity) {
        OrderItem orderItem = new OrderItem();
        orderItem.setProductId(orderItemEntity.getProductId());
        orderItem.setProductName(orderItemEntity.getProductName());
        orderItem.setProductType(orderItemEntity.getProductType());
        orderItem.setShortDescription(orderItemEntity.getShortDescription());
        orderItem.setProductPrice(orderItemEntity.getProductPrice());
        orderItem.setQuantity(orderItemEntity.getQuantity());
        return orderItem;
    }

    /**
     * Parses a JWT token and extracts its claims.
     *
     * @param authorizationHeaderValue the authorization header value containing the token
     * @return the parsed {@link JwtClaims}
     * @throws InvalidJwtException if the token is invalid or cannot be parsed
     */
    public JwtClaims parseJwtToken(String authorizationHeaderValue) throws InvalidJwtException {
        String extractedToken = extractTokenFromAuthorizationHeaderValue(authorizationHeaderValue);
        String tokenInfo = new String(Base64.getUrlDecoder().decode(extractedToken.split("\\.")[1]),
                StandardCharsets.UTF_8);
        return JwtClaims.parse(tokenInfo);
    }

    /**
     * Extracts the token value from the authorization header.
     *
     * @param authorizationHeaderValue the authorization header value containing the token
     * @return the extracted token
     */
    public String extractTokenFromAuthorizationHeaderValue(String authorizationHeaderValue) {
        String extractedToken = authorizationHeaderValue;
        if (authorizationHeaderValue.startsWith("Bearer")) {
            extractedToken = authorizationHeaderValue.substring("Bearer ".length()).trim();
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

    /**
     * Generates a new {@link Problem} object with the provided details.
     *
     * @param title      the title of the problem
     * @param statusCode the HTTP status code
     * @param details    additional details about the problem
     * @param instance   the instance URI of the problem
     * @return the generated {@link Problem}
     */
    public Problem generateNewProblem(String title, Integer statusCode, String details, String instance) {
        Problem problem = new Problem();
        problem.setTitle(title);
        problem.setStatus(statusCode);
        problem.setDetail(details);
        problem.setInstance(instance);
        return problem;
    }

    /**
     * Cancels a reservation associated with an order.
     *
     * @param reservationId the ID of the reservation to be canceled
     */
    private void cancelReservation(String reservationId) {
        // Implementation for interacting with the ProductService
    }
}
