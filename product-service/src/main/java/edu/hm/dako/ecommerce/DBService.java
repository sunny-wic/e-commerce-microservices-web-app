package edu.hm.dako.ecommerce;

import edu.hm.dako.model.Product;
import io.quarkus.runtime.Startup;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import jakarta.transaction.Transactional;

import java.util.List;

/**
 * Service class for interacting with the database to manage products, reservations and stocks.
 */
@Transactional
@ApplicationScoped
public class DBService {

    @Inject
    private EntityManager em;

    /**
     * Initializes the database with test products.
     */
    @Transactional
    @Startup
    void init() {
        ProductEntity productEntity1 = new ProductEntity();
        productEntity1.setName("Beach Flip-Flops");
        productEntity1.setPrice(19.99);
        productEntity1.setShortDescription("Lightweight flip-flops for the beach");
        productEntity1.setDescription("Comfortable flip-flops ideal for warm weather and casual outings.");
        productEntity1.setAvailableStock(10);
        productEntity1.setProductType("Flip-Flops");
        em.persist(productEntity1);

        ProductEntity productEntity2 = new ProductEntity();
        productEntity2.setName("Velocity Pro Runners");
        productEntity2.setPrice(49.99);
        productEntity2.setShortDescription("High-performance running shoes for athletes");
        productEntity2.setDescription("Engineered for maximum comfort and speed, these running shoes feature advanced cushioning and breathable materials. Ideal for runners aiming to achieve their personal best, whether on the track or the trail.");
        productEntity2.setAvailableStock(12);
        productEntity2.setProductType("Laufschuhe");
        em.persist(productEntity2);

        ProductEntity productEntity3 = new ProductEntity();
        productEntity3.setName("Trailblaze Runners");
        productEntity3.setPrice(59.99);
        productEntity3.setShortDescription("Rugged shoes for rocky terrain");
        productEntity3.setDescription("Providing stability and traction for off-road trails and mountain paths.");
        productEntity3.setAvailableStock(3);
        productEntity3.setProductType("Laufschuhe");
        em.persist(productEntity3);

        ProductEntity productEntity4 = new ProductEntity();
        productEntity4.setName("Limitless Street Kicks");
        productEntity4.setPrice(79.99);
        productEntity4.setShortDescription("Trend-setting sneakers for urban explorers");
        productEntity4.setDescription("The ultimate sneakers for trendsetters, combining cutting-edge design with unparalleled comfort. Perfect for making a statement in the streets and staying ahead in the fashion game.");
        productEntity4.setAvailableStock(0);
        productEntity4.setProductType("Sneaker");
        em.persist(productEntity4);

    }

    /**
     * Creates a ProductEntity from a Product and persists it in the database.
     *
     * @param entity The Product to be persisted.
     * @return The created ProductEntity.
     */
    public ProductEntity createEntity(final Product entity) {

        validateProductInput(entity);

        ProductEntity productEntity = new ProductEntity();
        productEntity.setName(entity.getName());
        productEntity.setPrice(entity.getPrice());
        productEntity.setShortDescription(entity.getShortDescription());
        productEntity.setDescription(entity.getDescription());
        productEntity.setProductType(entity.getProductType());
        productEntity.setAvailableStock(entity.getStock());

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
        if (entity.getProductType() == null || entity.getProductType().trim().isEmpty()) {
            throw new IllegalArgumentException("Product Type must not be null or empty");
        }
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
     * Restores the stock of products associated with a given reservation.
     *
     * @param reservationID The ID of the reservation whose product stock is to be restored.
     * @throws IllegalArgumentException If the reservation ID is null or invalid.
     */
    public void restoreStock(final Long reservationID) {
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

    /**
     * Saves the given reservation entity to the database.
     * This method persists the provided {@link ReservationEntity} object, making it
     * a part of the current transaction and storing it in the database.
     *
     * @param reservationEntity the reservation entity to be saved
     */
    public void saveReservation(final ReservationEntity reservationEntity) {
        em.persist(reservationEntity);
    }

    /**
     * Retrieves a reservation entity from the database based on the given reservation ID.
     *
     * @param reservationId the ID of the reservation to retrieve
     * @return the {@link ReservationEntity} corresponding to the given ID, or {@code null} if no entity is found
     */
    public ReservationEntity getReservationById(final Long reservationId) {
        // Die Reservierung anhand der ID aus der Datenbank abrufen
        return em.find(ReservationEntity.class, reservationId);
    }
}