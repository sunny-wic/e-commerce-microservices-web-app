package edu.hm.dako.ecommerce;

import edu.hm.dako.model.Reservation;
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
    @ElementCollection
    @CollectionTable(name = "reservation_product_items",
            joinColumns = @JoinColumn(name = "reservation_id"))
    private List<ReservationProductItems> reservationProductItems;
    private Reservation.ReservationsStatusEnum reservationStatus;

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

    public List<ReservationProductItems> getReservationProductItems() {
        return reservationProductItems;
    }

    public void setReservationProductItems(List<ReservationProductItems> reservationProductItems) {
        this.reservationProductItems = reservationProductItems;
    }

    public Reservation.ReservationsStatusEnum getReservationStatus() {
        return reservationStatus;
    }

    public void setReservationStatus (Reservation.ReservationsStatusEnum reservationStatus) {
        this.reservationStatus = reservationStatus;
    }
}
