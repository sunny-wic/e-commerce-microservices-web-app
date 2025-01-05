package edu.hm.dako.ecommerce;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.hm.dako.ApiClient;
import edu.hm.dako.ApiException;
import edu.hm.dako.product.ProductServiceApi;
import io.smallrye.reactive.messaging.annotations.Blocking;
import io.smallrye.reactive.messaging.ce.IncomingCloudEventMetadata;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.reactive.messaging.Incoming;
import org.eclipse.microprofile.reactive.messaging.Message;
import edu.hm.dako.checkout.model.Cart;
import edu.hm.dako.checkout.model.CartItem;
import edu.hm.dako.authentication.AuthenticationServiceApi;
import edu.hm.dako.authentication.model.LoginResultData;
import edu.hm.dako.authentication.model.LoginInfo;
import edu.hm.dako.product.model.ConfirmReservation201Response;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletionStage;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * This class consumes messages from a Kafka message broker.
 */
@Transactional
@ApplicationScoped
public class KafkaMessageConsumer {

    private static final Logger LOGGER = Logger.getLogger(KafkaMessageConsumer.class.getName());

    @Inject
    private ObjectMapper objectMapper;

    @Inject
    private DBService dbService;

    /**
     * Converts a {@link CartItem} into an {@link OrderItemEntity}.
     * Populates the {@link OrderItemEntity} fields based on the given {@link CartItem}
     * and associates it with the specified {@link OrderEntity}.
     *
     * @param cartItem  the {@link CartItem} containing product details
     * @param orderEntity the {@link OrderEntity} to associate with the resulting {@link OrderItemEntity}
     * @return a populated {@link OrderItemEntity} associated with the given {@link OrderEntity}
     */
    private static OrderItemEntity getOrderItemEntity(CartItem cartItem, OrderEntity orderEntity) {
        OrderItemEntity orderItemEntity = new OrderItemEntity();
        orderItemEntity.setOrderEntity(orderEntity);
        orderItemEntity.setProductId(cartItem.getProductId());
        orderItemEntity.setProductName(cartItem.getName());
        orderItemEntity.setProductType(cartItem.getProductType());
        orderItemEntity.setShortDescription(cartItem.getShortDescription());
        orderItemEntity.setProductPrice(cartItem.getPrice());
        orderItemEntity.setQuantity(cartItem.getAmount());
        return orderItemEntity;
    }

    /**
     * This method is called whenever a new message is available in the Kafka message broker.
     *
     * @param messageData - the message data that was received from the Kafka message broker.
     * @return - Void (no return value)
     * @throws JsonProcessingException - in case the data could not be parsed.
     */
    @Blocking
    @Incoming("orders")
    public CompletionStage<Void> process(final Message<String> messageData) throws JsonProcessingException, ApiException {
        // get cloud-event data from message data
        IncomingCloudEventMetadata<String> cloudEventMetadata = messageData.getMetadata(IncomingCloudEventMetadata.class)
                .orElseThrow(() -> new IllegalArgumentException("Expected a Cloud Event"));

        LOGGER.log(Level.INFO, () -> String.format("Received Cloud Events (spec-version: %s): source:  '%s', type: '%s', subject: '%s', data: '%s' ",
                cloudEventMetadata.getSpecVersion(),
                cloudEventMetadata.getSource(),
                cloudEventMetadata.getType(),
                cloudEventMetadata.getSubject().orElse("no subject"),
                cloudEventMetadata.getData()));

        // parse data object from cloud event - necessary if MDA is used, not when EDA is used
        Cart cartInfo = objectMapper.readValue(cloudEventMetadata.getData(), Cart.class);

        LOGGER.info("Successfully parsed data received from Checkout " + cartInfo);
        if (confirmReservation(cartInfo.getReservationId())) {
            convertCartToOrderEntity(cartInfo);
        }
        return messageData.ack();
    }

    /**
     * Confirms a reservation for the given basket.
     *
     * @param reservationId for ProductService to identify
     * @return true if the reservation was successfully confirmed, false otherwise
     */
    private boolean confirmReservation(Long reservationId) throws ApiException {
        ApiClient apiClient = new ApiClient();
        apiClient.setBasePath("http://localhost:8081");
        ApiClient apiClientProduct = getApiClient(apiClient);
        ProductServiceApi productServiceApi = new ProductServiceApi(apiClientProduct);
        ConfirmReservation201Response confirmReservation = productServiceApi.confirmReservation(reservationId);
        return confirmReservation.getReservationsStatus().equals(ConfirmReservation201Response.ReservationsStatusEnum.CONFIRMED);
    }

    private static ApiClient getApiClient(ApiClient apiClient) throws ApiException {
        AuthenticationServiceApi authenticationServiceApi = new AuthenticationServiceApi(apiClient);
        LoginInfo loginInfo = new LoginInfo();
        loginInfo.setEmail("order-service@dako.com");
        loginInfo.setPassword("order-service");
        LoginResultData loginResultData = authenticationServiceApi.login(loginInfo);

        ApiClient apiClientProduct = new ApiClient();
        apiClientProduct.setBasePath("http://localhost:8082");
        apiClientProduct.addDefaultHeader("Authorization", "Bearer " + loginResultData.getAccessToken());
        return apiClientProduct;
    }

    /**
     * Converts a {@link Cart} object to an {@link OrderEntity}.
     * Maps the basket details and its items to their respective entity representations.
     *
     * @param cartInfo the {@link Cart} object to be converted
     */
    public void convertCartToOrderEntity(final Cart cartInfo) {
        LOGGER.info("Converting Basket to OrderEntity for basketId: " + cartInfo.getCartId());
        OrderEntity orderEntity = new OrderEntity();
        orderEntity.setUserId(cartInfo.getUserId());
        orderEntity.setReservationId(cartInfo.getReservationId());
        LOGGER.fine("OrderFields without Items mapped for basketId: " + cartInfo.getCartId());

        // Convert basket items to order item entities
        List<OrderItemEntity> orderItemEntityList = new ArrayList<>();
        if (cartInfo.getCartItems() != null) {
            LOGGER.info("Mapping " + cartInfo.getCartItems().size() + " basket items to order item entities.");
            for (CartItem cartItem : cartInfo.getCartItems()) {
                OrderItemEntity orderItemEntity = getOrderItemEntity(cartItem, orderEntity);
                orderItemEntityList.add(orderItemEntity);
            }
            orderEntity.setOrderItemEntities(orderItemEntityList);
            LOGGER.fine("Order item entities successfully mapped for OrderEntity ID: " + cartInfo.getCartId());

        }

        LOGGER.info("Basket successfully converted to OrderEntity for basket ID: " + cartInfo.getCartId());
        LOGGER.info("OrderEntity: " + orderEntity.getUserId());
        LOGGER.info("OrderEntity: " + orderEntity.getReservationId());
        LOGGER.info("OrderEntity: " + orderEntity.getStatus());
        LOGGER.info("OrderEntity Item 1: " + orderEntity.getOrderItemEntities().getFirst().getProductName());
        dbService.createOrder(orderEntity);
    }
}
