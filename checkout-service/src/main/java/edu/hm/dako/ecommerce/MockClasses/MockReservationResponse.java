package edu.hm.dako.ecommerce.MockClasses;

/**
 * Represents a mock response for a reservation.
 * This class is used to simulate a reservation response, containing
 * a reservation ID and its status. It is typically used for testing purposes.
 */
public class MockReservationResponse {

    private String reservationId;
    private MockReservationStatus status;

    public String getReservationId() {
        return reservationId;
    }

    public void setReservationId(String reservationId) {
        this.reservationId = reservationId;
    }

    public MockReservationStatus getStatus() {
        return status;
    }

    public void setStatus(MockReservationStatus status) {
        this.status = status;
    }
}
