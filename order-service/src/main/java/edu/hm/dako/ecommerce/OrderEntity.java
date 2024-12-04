package edu.hm.dako.ecommerce;

import jakarta.persistence.*;

import java.util.List;

/**
 * Represents an order in the e-commerce system.
 * This entity contains information about the order, including its ID, the associated user,
 * the reservation ID, the list of order items, and its status.
 */
@Entity
public class OrderEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long orderId;
    //@Column(name = "userId")
    private String userId;
    //@Column(name = "reservationId")
    private String reservationId;
    //@Column(name = "status")
    private String status;

    //@ElementCollection(fetch = FetchType.EAGER)
    //@CollectionTable(name = "orderItemEntities", joinColumns =
    //@JoinColumn(name = "orderId")) // Setzt die Fremdschlüssel-Spalte in OrderItemEntity
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItemEntity> orderItemEntities;

    /**
     * Gets the order ID.
     * default
     */
    public OrderEntity() {

    }

    /**
     * Gets the order ID.
     *
     * @return the unique identifier of the order.
     */

    public Long getOrderId() {
        return orderId;
    }

    /**
     * Sets the order ID.
     *
     * @param orderId the unique identifier of the order.
     */
    public void setOrderId(final Long orderId) {
        this.orderId = orderId;
    }

    /**
     * Gets the user ID.
     *
     * @return the unique identifier of the user placing the order.
     */
    public String getUserId() {
        return userId;
    }

    /**
     * Sets the user ID.
     *
     * @param userId the unique identifier of the user placing the order.
     */
    public void setUserId(final String userId) {
        this.userId = userId;
    }

    /**
     * Gets the reservation ID.
     *
     * @return the reservation ID associated with the order.
     */
    public String getReservationId() {
        return reservationId;
    }

    /**
     * Sets the reservation ID.
     *
     * @param reservationId the reservation ID associated with the order.
     */
    public void setReservationId(final String reservationId) {
        this.reservationId = reservationId;
    }

    /**
     * Gets the list of order items.
     *
     * @return the list of items in the order.
     */
    public List<OrderItemEntity> getOrderItemEntities() {
        return orderItemEntities;
    }

    /**
     * Sets the list of order items.
     *
     * @param orderItemEntities the list of items to be associated with the order.
     */
    public void setOrderItemEntities(final List<OrderItemEntity> orderItemEntities) {
        this.orderItemEntities = orderItemEntities;
    }

    /**
     * Gets the status of the order.
     *
     * @return the current status of the order (e.g., "pending", "shipped").
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets the status of the order.
     *
     * @param status the current status of the order (e.g., "pending", "shipped").
     */
    public void setStatus(final String status) {
        this.status = status;
    }
}
