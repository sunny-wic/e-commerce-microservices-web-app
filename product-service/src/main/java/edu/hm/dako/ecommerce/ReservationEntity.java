package edu.hm.dako.ecommerce;

import jakarta.persistence.*;

import java.util.List;

/**
 * Representing a reservation in the database.
 */
@Entity
public class ReservationEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String status;
    @ElementCollection
    @CollectionTable(name = "reservation_product_items",
            joinColumns = @JoinColumn(name = "reservation_id"))
    private List<ReservationProductItems> reservationProductItems;
    @Enumerated(EnumType.STRING)
    private ReservationStatus reservationStatus;

    /**
     * Gets the ID of the reservation.
     *
     * @return The ID of the reservation.
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the ID of the reservation.
     *
     * @param id The ID to be set.
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * Gets the status of the reservation.
     *
     * @return The status of the reservation.
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets the status of the reservation.
     *
     * @param status The status to be set.
     */
    public void setStatus(final String status) {
        this.status = status;
    }

    public List<ReservationProductItems> getReservationProductItems() {
        return reservationProductItems;
    }

    public void setReservationProductItems(List<ReservationProductItems> reservationProductItems) {
        this.reservationProductItems = reservationProductItems;
    }

    public ReservationStatus getReservationStatus() {
        return reservationStatus;
    }

    public void setReservationStatus(ReservationStatus reservationStatus) {
        this.reservationStatus = reservationStatus;
    }
}
