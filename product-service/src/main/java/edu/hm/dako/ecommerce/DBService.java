package edu.hm.dako.ecommerce;

import edu.hm.dako.model.Product;
import edu.hm.dako.model.Reservation;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.logging.Logger;

import static edu.hm.dako.ecommerce.ProductService.LOGGER;

/**
 * Service class for interacting with the database to manage products, reservations and stocks.
 */
@Transactional
@ApplicationScoped
public class DBService {

    @Inject
    private EntityManager em;

    /**
     * Creates a ProductEntity from a Product and persists it in the database.
     *
     * @param entity The Product to be persisted.
     * @return The created ProductEntity.
     */
    public ProductEntity createEntity(final Product entity) {
        // Eingaben validieren
        validateProductInput(entity);
        // Neue Entität erstellen
        ProductEntity productEntity = new ProductEntity();
        productEntity.setName(entity.getName());
        productEntity.setPrice(entity.getPrice());
        productEntity.setShortDescription(entity.getShortDescription());
        productEntity.setDescription(entity.getDescription());
        // In Datenbank persistieren
        productEntity.setAvailableStock(entity.getStock());
        productEntity.setId(entity.getId());
        em.persist(productEntity);
        return productEntity;
    }

    /**
     * Validates the input of a Product entity to ensure all required fields
     * are properly populated and contain valid values.
     *
     * @param entity The Product entity to be validated.
     */
    private void validateProductInput(final Product entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Product cannot be null");
        }

        if (entity.getName() == null || entity.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Product name must not be null or empty");
        }

        if (entity.getPrice() == null || entity.getPrice() <= 0) {
            throw new IllegalArgumentException("Price must not be null and should be greater than zero");
        }

        if (entity.getShortDescription() == null || entity.getShortDescription().trim().isEmpty()) {
            throw new IllegalArgumentException("Short description must not be null or empty");
        }

        if (entity.getDescription() == null || entity.getDescription().trim().isEmpty()) {
            throw new IllegalArgumentException("Description must not be null or empty");
        }

        if (entity.getStock() == null || entity.getStock() < 0) {
            throw new IllegalArgumentException("Stock must not be null or negative");
        }
    }

    /**
     * Retrieves a ProductEntity from the database based on its ID.
     *
     * @param id The ID of the product.
     * @return The ProductEntity with the specified ID.
     */
    public ProductEntity getProductEntity(final Long id) {
        return em.find(ProductEntity.class, id);
    }

    /**
     * Removes a product with the specified ID from the database.
     *
     * @param id The ID of the product to be removed.
     */
    public void removeProductWithID(final Long id) {
        em.remove(em.find(ProductEntity.class, id));
    }

    /**
     * Removes a reservation with the specified ID from the database.
     *
     * @param id The ID of the reservation to be removed.
     */
    public void removeReservationWithID(final Long id) {
        em.remove(em.find(ReservationEntity.class, id));
    }

    /**
     * Checks if there is enough stock for Reservation.
     *
     * @param productID The ID of the product.
     * @param quantity  The quantity to check.
     * @return True if there is enough stock
     */
    public boolean stockIsAvailable(final Long productID, final int quantity) {
        ProductEntity product = em.find(ProductEntity.class, productID);
        return product != null && product.getAvailableStock() >= quantity;
    }

    /**
     * Aborts a reservation by removing the reserved status.
     *
     * @param reservationID The ID of the reservation to be aborted.
     */
    public void abortReservation(final Long reservationID) {
        List<ReservationProductItems> items = em.createQuery(
                        "SELECT ri FROM ReservationProductItems ri WHERE ri.reservationId = :reservationId", ReservationProductItems.class)
                .setParameter("reservationId", reservationID)
                .getResultList();
        for (ReservationProductItems item : items) {
            ProductEntity productEntity = em.find(ProductEntity.class, item.getProductId());
            if (productEntity != null) {
                productEntity.setAvailableStock(productEntity.getAvailableStock() + item.getQuantity());
            }
        }
    }

    /**
     * Reserves products for a given reservation ID, product ID, and quantity.
     *
     * @param reservationID The ID of the reservation.
     * @param productID     The ID of the product.
     * @param quantity      The quantity to reserve.
     */
    @Transactional
    public void reserveProductsInDB(final Long reservationID, final Long productID, final int quantity) {
        ProductEntity productEntity = em.find(ProductEntity.class, productID);
        if (productEntity != null) {
            // Überprüfen, ob genug verfügbarer Lagerbestand vorhanden ist
            if (productEntity.getAvailableStock() >= quantity) {
                productEntity.setAvailableStock(productEntity.getAvailableStock() - quantity);  // Verringere availableStock

                ReservationProductItems reservationProductItems = new ReservationProductItems();
                reservationProductItems.setReservationId(reservationID);
                reservationProductItems.setProductId(productID);
                reservationProductItems.setQuantity(quantity);
                em.persist(reservationProductItems);
            }
        }
    }

    /**
     * Retrieves a list of all products from the database.
     *
     * @return The list of all products.
     */
    public List<ProductEntity> getAllProductsFromDB() {
        Query query = em.createQuery("select t from " + ProductEntity.class.getName() + " t", ProductEntity.class);
        return query.getResultList();
    }

    /**
     * Retrieves a list of all reservations from the database.
     *
     * @return The list of all reservations.
     */
    public List<ReservationEntity> getAllReservationsFromDB() {
        Query query = em.createQuery("select t from " + ReservationEntity.class.getName() + " t", ReservationEntity.class);
        return query.getResultList();
    }

    public Long createReservationId() {
        Long uniqueId;
        do {
            uniqueId = generateUniqueReservationId();
        } while (doesReservationIdExist(uniqueId));
        return uniqueId;
    }

    /**
     * Generates a unique reservation ID as a Long.
     *
     * @return A random four-digit Long value between 1000 and 9999.
     */
    private Long generateUniqueReservationId() {
        // Generate a random number between 1000 and 9999
        return 1000L + (long) (Math.random() * 9000);
    }

    /**
     * Checks if a given reservation ID already exists in the database.
     *
     * @param reservationId The reservation ID to check as a Long.
     * @return True if the reservation ID exists in the database, false otherwise.
     */
    private boolean doesReservationIdExist(Long reservationId) {
        // Convert Long to String and check if it exists in the database
        ReservationEntity reservationEntity = em.find(ReservationEntity.class, reservationId);
        return reservationEntity != null;
    }

    /**
     * Saves the given reservation entity to the database.
     * This method persists the provided {@link ReservationEntity} object, making it
     * a part of the current transaction and storing it in the database.
     *
     * @param reservationEntity the reservation entity to be saved
     */
    public void saveReservation(ReservationEntity reservationEntity) {
        em.persist(reservationEntity);
    }

    /**
     * Retrieves a reservation entity from the database based on the given reservation ID.
     *
     * @param reservationId the ID of the reservation to retrieve
     * @return the {@link ReservationEntity} corresponding to the given ID, or {@code null} if no entity is found
     */
    public ReservationEntity getReservationById(Long reservationId) {
        // Die Reservierung anhand der ID aus der Datenbank abrufen
        return em.find(ReservationEntity.class, reservationId);
    }
}