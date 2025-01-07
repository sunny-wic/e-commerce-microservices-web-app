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
    @OneToMany(mappedBy = "reservation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ReservationProductItems> reservationProductItems;
    private Reservation.ReservationsStatusEnum reservationStatus;
    private String userId;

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
     * List of reservation items.
     *
     * @return reservationProductItems with product id and specified quantity.
     */
    public List<ReservationProductItems> getReservationProductItems() {
        return reservationProductItems;
    }

    /**
     * Sets a list of reservation items.
     * @param reservationProductItems The List with ReservationProduct-Items to be set.
     */
    public void setReservationProductItems(final List<ReservationProductItems> reservationProductItems) {
        this.reservationProductItems = reservationProductItems;
    }

    /**
     * Retrieves the current status of the reservation.
     *
     * @return the reservation status as an enum value of ReservationsStatusEnum.
     */
    public Reservation.ReservationsStatusEnum getReservationStatus() {
        return reservationStatus;
    }

    /**
     * Sets the status of the reservation.
     *
     * @param reservationStatus the new status of the reservation, represented as an enum value of ReservationsStatusEnum.
     */
    public void setReservationStatus(final Reservation.ReservationsStatusEnum reservationStatus) {
        this.reservationStatus = reservationStatus;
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
}
