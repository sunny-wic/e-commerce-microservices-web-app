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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getReservationId() {
        return reservationId;
    }

    public void setReservationId(Long reservationId) {
        this.reservationId = reservationId;
    }

    public Long getProductId() {
        return this.productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Integer getQuantity() {
        return this.quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

}
