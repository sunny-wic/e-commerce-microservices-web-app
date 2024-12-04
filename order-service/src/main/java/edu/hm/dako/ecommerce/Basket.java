package edu.hm.dako.ecommerce;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;

/**
 * Represents a shopping basket, containing information about the user,
 * reservation, and items.
 */
@ApplicationScoped
@Transactional
public class Basket {

    @Inject
    private DBService dbService;

    private String id;
    private String userId;
    private String reservationId;
    private BasketItem basketItem;
    private List<BasketItem> basketItems;
    private String status;
    private KafkaMessageConsumer kafkaMessageConsumer;

    /**
     * Gets the unique identifier of the basket.
     *
     * @return the basket ID
     */
    public String getId() {
        return id;
    }

    /**
     * Sets the unique identifier of the basket.
     *
     * @param id the basket ID
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * Gets the user ID associated with the basket.
     *
     * @return the user ID
     */
    public String getUserId() {
        return userId;
    }

    /**
     * Sets the user ID associated with the basket.
     *
     * @param userId the user ID
     */
    public void setUserId(String userId) {
        this.userId = userId;
    }

    /**
     * Gets the reservation ID associated with the basket.
     *
     * @return the reservation ID
     */
    public String getReservationId() {
        return reservationId;
    }

    /**
     * Sets the reservation ID associated with the basket.
     *
     * @param reservationId the reservation ID
     */
    public void setReservationId(String reservationId) {
        this.reservationId = reservationId;
    }

    /**
     * Gets the single {@link BasketItem} in the basket.
     *
     * @return the single basket item
     */
    public BasketItem getBasketItem() {
        return basketItem;
    }

    /**
     * Sets the single {@link BasketItem} in the basket.
     *
     * @param basketItem the single basket item
     */
    public void setBasketItem(BasketItem basketItem) {
        this.basketItem = basketItem;
    }

    /**
     * Gets the list of {@link BasketItem} objects in the basket.
     *
     * @return the list of basket items
     */
    public List<BasketItem> getBasketItems() {
        return basketItems;
    }

    /**
     * Sets the list of {@link BasketItem} objects in the basket.
     *
     * @param basketItems the list of basket items
     */
    public void setBasketItems(List<BasketItem> basketItems) {
        this.basketItems = basketItems;
    }

    /**
     * Gets the current status of the basket.
     *
     * @return the status of the basket
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets the current status of the basket.
     *
     * @param status the status of the basket
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Returns a string representation of the basket, including its ID,
     * user ID, reservation ID, and basket items.
     *
     * @return a string representation of the basket
     */
    @Override
    public String toString() {
        return "Basket{"
                + "id='" + id + '\''
                + ", userId='" + userId + '\''
                + ", reservationId='" + reservationId + '\''
                + ", basketItems=" + (basketItems != null ? basketItems.toString() : "null")
                + '}';
    }
}
