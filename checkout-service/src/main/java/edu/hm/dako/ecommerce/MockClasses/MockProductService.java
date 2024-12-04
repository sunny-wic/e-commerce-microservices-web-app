package edu.hm.dako.ecommerce.MockClasses;

import edu.hm.dako.ecommerce.Entity.CartEntity;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.UUID;

/**
 * A mock implementation for testing purposes.
 * This class simulates the behavior of a specific component or service
 * to facilitate unit testing without relying on actual implementations.
 */
@ApplicationScoped
public class MockProductService {

    /**
     * Simulates the reservation of a cart and returns a mock reservation response.
     *
     * @param cartEntity the {@link CartEntity} to be reserved.
     * @return a {@link MockReservationResponse} containing a simulated reservation ID and the reservation status.
     * The method checks if the cart contains items:
     * - If the cart is empty, the reservation status is set to {@code DENIED}.
     * - If the cart contains items, the reservation status is set to {@code SUCCESS}.
     *
     * A unique reservation ID is generated and included in the response.
     */
    public MockReservationResponse reserveCart(CartEntity cartEntity) {
        MockReservationResponse reservationResponse = new MockReservationResponse();
        MockReservationStatus status;

        if (cartEntity.getCartItems().isEmpty()) {
            status = MockReservationStatus.DENIED;
        } else {
            status = MockReservationStatus.SUCCESS;
        }

        String simulatedReservationId = "Mock-Reservation ID: " + UUID.randomUUID();
        reservationResponse.setReservationId(simulatedReservationId);
        reservationResponse.setStatus(status);
        return reservationResponse;
    }
}
