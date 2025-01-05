package edu.hm.dako.ecommerce.Services;

import edu.hm.dako.ApiClient;
import edu.hm.dako.ApiException;
import edu.hm.dako.ecommerce.DBService;
import edu.hm.dako.ecommerce.Entity.CartEntity;
import edu.hm.dako.ecommerce.Entity.CartItemEntity;
import edu.hm.dako.model.Cart;
import edu.hm.dako.model.CartItem;
import edu.hm.dako.product.ProductServiceApi;
import edu.hm.dako.product.model.Reservation;
import edu.hm.dako.product.model.ReservationItem;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.Comparator;
import java.util.List;

import static org.eclipse.microprofile.reactive.messaging.Message.LOGGER;

/**
 * Service-Klasse zur Verwaltung von Reservierungen.
 * Diese Klasse bietet Funktionen, um einen Warenkorb in eine Reservierung umzuwandeln.
 * Sie interagiert mit dem DBService, um Warenkorbdaten abzurufen,
 * und kommuniziert mit der ProductService API, um Produkte zu reservieren.
 */
@ApplicationScoped
public class ReservationService {

    @Inject
    private DBService dbService;

    @Inject
    private Converter converter;

    /**
     * Konvertiert einen Warenkorb in eine Reservierung und aktualisiert den Warenkorb mit der Reservierungs-ID.
     *
     * @param cart                     Der Warenkorb, der in eine Reservierung umgewandelt werden soll.
     * @param userId                   Die Benutzer-ID, die den Warenkorb identifiziert.
     * @param authorizationHeaderValue Der Autorisierungstoken.
     * @return Der aktualisierte Warenkorb mit der Reservierungs-ID.
     * @throws ApiException Wenn es Probleme bei der API-Kommunikation oder der Datenbankinteraktion gibt.
     */
    public Cart convertCartToReservation(final Cart cart, final String userId, final String authorizationHeaderValue) throws ApiException {
        // Warenkorbdetails aus der Datenbank abrufen
        CartEntity cartEntity = getCartEntityByUserId(userId);

        // Eine Reservierung aus der Warenkorb-Entität erstellen
        Reservation reservation = createReservationFromCartEntity(cartEntity);

        LOGGER.info("Reservierungsanfrage, die an ProductService gesendet wird: " + reservation);

        // Produkte mit der ProductService API reservieren
        Reservation reservationResult = reserveProducts(reservation, authorizationHeaderValue);

        LOGGER.info("Reservierungsergebnis vom ProductService erhalten: " + reservationResult.getReservationsStatus());

        // Original-Warenkorb mit der Reservierungs-ID aktualisieren
        updateCartWithReservation(cart, reservationResult);

        // Aktualisierten Warenkorb zurückgeben
        return cart;
    }

    /**
     * Ruft die CartEntity für eine gegebene Benutzer-ID aus der Datenbank ab.
     *
     * @param userId Die Benutzer-ID, um die CartEntity zu identifizieren.
     * @return Die CartEntity für die angegebene Benutzer-ID.
     * @throws ApiException Wenn die CartEntity nicht gefunden wird.
     */
    private CartEntity getCartEntityByUserId(final String userId) throws ApiException {
        List<CartEntity> cartEntities = dbService.getCartsByUserId(userId);

        if (cartEntities.isEmpty()) {
            throw new ApiException("Kein Warenkorb für die angegebene Benutzer-ID gefunden.");
        }

        return cartEntities.stream()
                .max(Comparator.comparing(CartEntity::getId))
                .orElseThrow(() -> new ApiException("Keine gültige CartEntity gefunden."));
    }

    /**
     * Erstellt ein Reservierungsobjekt aus einer CartEntity.
     *
     * @param cartEntity Die CartEntity, die konvertiert werden soll.
     * @return Das erstellte Reservierungsobjekt.
     */
    private Reservation createReservationFromCartEntity(final CartEntity cartEntity) {
        Reservation reservation = new Reservation();
        reservation.setReservationsStatus(reservation.getReservationsStatus());
        cartEntity.getCartItems().forEach(item -> {
            ReservationItem reservationItem = createReservationItemFromCartItem(item);
            reservation.addReservationItemsItem(reservationItem);
        });

        return reservation;
    }

    /**
     * Konvertiert ein CartItemEntity in ein ReservationItem.
     *
     * @param cartItemEntity Das CartItemEntity, das konvertiert werden soll.
     * @return Das erstellte ReservationItem.
     */
    private ReservationItem createReservationItemFromCartItem(final CartItemEntity cartItemEntity) {
        CartItem cartItem = converter.mapToCartItemModel(cartItemEntity);
        ReservationItem reservationItem = new ReservationItem();
        reservationItem.setProductId(cartItemEntity.getProductId());
        reservationItem.setQuantity(cartItem.getAmount());
        return reservationItem;
    }

    /**
     * Reserviert Produkte durch Kommunikation mit der ProductService API.
     *
     * @param reservation              Die Reservierung, die verarbeitet werden soll.
     * @param authorizationHeaderValue Der Autorisierungstoken für den API-Zugriff.
     * @return Das Ergebnis der Reservierung von der ProductService API.
     * @throws ApiException Wenn es Probleme bei der API-Kommunikation gibt.
     */
    private Reservation reserveProducts(final Reservation reservation, final String authorizationHeaderValue) throws ApiException {
        ApiClient apiClient = createApiClient(authorizationHeaderValue);
        ProductServiceApi productServiceApi = new ProductServiceApi(apiClient);
        return productServiceApi.reserveProduct(reservation);
    }

    /**
     * Erstellt einen ApiClient für die Kommunikation mit externen Diensten.
     *
     * @param authorizationHeaderValue Der Autorisierungstoken für den API-Zugriff.
     * @return Die konfigurierte ApiClient-Instanz.
     */
    private ApiClient createApiClient(final String authorizationHeaderValue) {
        ApiClient apiClient = new ApiClient();
        apiClient.setBasePath("http://localhost:8082");
        apiClient.addDefaultHeader("Authorization", authorizationHeaderValue);
        return apiClient;
    }

    /**
     * Aktualisiert den Warenkorb mit einer Reservierungs-ID aus dem Reservierungsergebnis.
     *
     * @param cart              Der Warenkorb, der aktualisiert werden soll.
     * @param reservationResult Das Reservierungsergebnis mit der Reservierungs-ID.
     */
    private void updateCartWithReservation(final Cart cart, final Reservation reservationResult) {
        if (reservationResult != null && reservationResult.getId() != null) {
            cart.setReservationId(Long.valueOf((String.valueOf(reservationResult.getId()))));
        }
    }
}
