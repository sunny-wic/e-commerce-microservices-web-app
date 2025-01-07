package edu.hm.dako.ecommerce;

import jakarta.persistence.*;

/**
 * Representing the reservation items.
 */
@Entity
public class ReservationProductItems {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Primärschlüssel für diese Entität
    private Long reservationId;
    private Long productId;
    private Integer quantity;
    @ManyToOne
    @JoinColumn(name = "reservation_id")
    private ReservationEntity reservation;

    /**
     * Retrieves the unique identifier of this entity.
     *
     * @return the unique identifier (ID) of the entity.
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the unique identifier of this entity.
     *
     * @param id the unique identifier (ID) to be set.
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * Retrieves the ID of the associated reservation.
     *
     * @return the reservation ID.
     */
    public Long getReservationId() {
        return reservationId;
    }

    /**
     * Sets the ID of the associated reservation.
     *
     * @param reservationId the reservation ID to be set.
     */
    public void setReservationId(final Long reservationId) {
        this.reservationId = reservationId;
    }

    /**
     * Retrieves the ID of the associated product.
     *
     * @return the product ID.
     */
    public Long getProductId() {
        return this.productId;
    }

    /**
     * Sets the ID of the associated product.
     *
     * @param productId the product ID to be set.
     */
    public void setProductId(final Long productId) {
        this.productId = productId;
    }

    /**
     * Retrieves the quantity of the product reserved.
     *
     * @return the quantity of the reserved product.
     */
    public Integer getQuantity() {
        return this.quantity;
    }

    /**
     * Sets the quantity of the product to be reserved.
     *
     * @param quantity the quantity of the reserved product to be set.
     */
    public void setQuantity(final Integer quantity) {
        this.quantity = quantity;
    }

}
