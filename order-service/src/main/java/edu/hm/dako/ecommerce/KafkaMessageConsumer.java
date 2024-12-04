package edu.hm.dako.ecommerce;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.smallrye.reactive.messaging.annotations.Blocking;
import io.smallrye.reactive.messaging.ce.IncomingCloudEventMetadata;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.reactive.messaging.Incoming;
import org.eclipse.microprofile.reactive.messaging.Message;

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
     * Converts a {@link BasketItem} into an {@link OrderItemEntity}.
     * Populates the {@link OrderItemEntity} fields based on the given {@link BasketItem}
     * and associates it with the specified {@link OrderEntity}.
     *
     * @param basketItem  the {@link BasketItem} containing product details
     * @param orderEntity the {@link OrderEntity} to associate with the resulting {@link OrderItemEntity}
     * @return a populated {@link OrderItemEntity} associated with the given {@link OrderEntity}
     */
    private static OrderItemEntity getOrderItemEntity(BasketItem basketItem, OrderEntity orderEntity) {
        OrderItemEntity orderItemEntity = new OrderItemEntity();
        orderItemEntity.setOrderEntity(orderEntity);
        orderItemEntity.setProductId(basketItem.getProductId());
        orderItemEntity.setProductName(basketItem.getProductName());
        orderItemEntity.setProductType(basketItem.getProductType());
        orderItemEntity.setShortDescription(basketItem.getShortDescription());
        orderItemEntity.setProductPrice(basketItem.getProductPrice());
        orderItemEntity.setQuantity(basketItem.getQuantity());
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
    public CompletionStage<Void> process(final Message<String> messageData) throws JsonProcessingException {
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
        Basket basketInfo = objectMapper.readValue(cloudEventMetadata.getData(), Basket.class);

        LOGGER.info("Successfully parsed data received from Checkout " + basketInfo);
        if (confirmReservation(basketInfo.getReservationId())) {
            convertBasketToOrderEntity(basketInfo);
        }
        return messageData.ack();
    }

    /**
     * Confirms a reservation for the given basket.
     *
     * @param reservationId for ProductService to identify
     * @return true if the reservation was successfully confirmed, false otherwise
     */
    private boolean confirmReservation(String reservationId) {
        // something for ProductService
        return true;
    }

    /**
     * Converts a {@link Basket} object to an {@link OrderEntity}.
     * Maps the basket details and its items to their respective entity representations.
     *
     * @param basketInfo the {@link Basket} object to be converted
     */
    public void convertBasketToOrderEntity(final Basket basketInfo) {
        LOGGER.info("Converting Basket to OrderEntity for basketId: " + basketInfo.getId());
        OrderEntity orderEntity = new OrderEntity();
        orderEntity.setUserId(basketInfo.getUserId());
        orderEntity.setReservationId(basketInfo.getReservationId());
        orderEntity.setStatus(basketInfo.getStatus());
        LOGGER.fine("OrderFields without Items mapped for basketId: " + basketInfo.getId());

        // Convert basket items to order item entities
        List<OrderItemEntity> orderItemEntityList = new ArrayList<>();
        LOGGER.info("Mapping " + basketInfo.getBasketItems().size() + " basket items to order item entities.");
        for (BasketItem basketItem : basketInfo.getBasketItems()) {
            OrderItemEntity orderItemEntity = getOrderItemEntity(basketItem, orderEntity);
            orderItemEntityList.add(orderItemEntity);
        }
        orderEntity.setOrderItemEntities(orderItemEntityList);
        LOGGER.fine("Order item entities successfully mapped for OrderEntity ID: " + basketInfo.getId());

        LOGGER.info("Basket successfully converted to OrderEntity for basket ID: " + basketInfo.getId());
        dbService.createOrder(orderEntity);
    }
}
