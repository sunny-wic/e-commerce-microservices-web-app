package edu.hm.dako.ecommerce;

import edu.hm.dako.model.Product;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Objects;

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
        productEntity.setReservedStock(0);

        Long uniqueId;
        do {
            uniqueId = generateUniqueProductId();
        } while (doesProductIdExist(uniqueId));

        productEntity.setId(uniqueId);

        em.persist(productEntity);
        if (productEntity.getAvailableStock() > 0) {
            createStock(productEntity.getAvailableStock(), productEntity.getId(), productEntity.getName());
        }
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

    private void createStock(final Integer stock, final Long id, final String name) {
        for (int i = 0; i < stock; i++) {
            // Stock Eintrag erstellen
            Stock stockOfProduct = new Stock();
            stockOfProduct.setProdID(String.valueOf(id));
            stockOfProduct.setName(name);
            stockOfProduct.setReserved(false);
            em.persist(stockOfProduct);
        }
    }

    /**
     * Generates a unique product ID as a Long.
     *
     * @return A random Long value between 0 and 999.
     */
    private Long generateUniqueProductId() {
        // Zufällige Zahl zwischen 0 und 999 generieren
        return (long) (Math.random() * 1000);
    }

    /**
     * Checks if a given product ID already exists in the database.
     *
     * @param productId The product ID to check as a Long.
     * @return True if the product ID exists in the database, false otherwise.
     */
    private boolean doesProductIdExist(Long productId) {
        ProductEntity productEntity = em.find(ProductEntity.class, productId);
        return productEntity != null;
    }

    /**
     * Creates a new reservation and persists it in the database.
     *
     * @return The created ReservationEntity.
     */
    public ReservationEntity createReservation() {
        ReservationEntity reservation = new ReservationEntity();
        em.persist(reservation);
        return reservation;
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
     * Removes a ProductEntity from the database.
     *
     * @param entity The ProductEntity to be removed.
     */
    public void removeEntity(final ProductEntity entity) {
        em.remove(entity);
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
     * Releases a reservation by updating the stock and removing reserved items.
     *
     * @param reservationID The ID of the reservation to be released.
     */
    public void releaseReservation(final String reservationID) {

        for (Stock stock : getAllStocksFromDB()) {

            if (Objects.equals(stock.getReservedTo(), reservationID)) {
                reduceStock(stock.getProdID());
            }
        }
    }

    /**
     * Gets the items back from a reservation by adding them to the stock.
     *
     * @param reservationID The ID of the reservation.
     */
    public void getItemsBack(final String reservationID) {

        for (Stock stock : getAllStocksFromDB()) {

            if (Objects.equals(stock.getReservedTo(), reservationID)) {
                // Bestand aktualisieren
                addStock(stock.getProdID());
                stock.setReserved(false);
                stock.setReservedTo(null);
            }
        }
    }

    /**
     * Increases the stock of a product by one.
     * @param id
     */
    private void addStock(final String id) {
        ProductEntity product = getProductEntity(Long.valueOf(id));
        product.setAvailableStock(product.getAvailableStock() + 1);
    }

    /**
     * Reduces the stock of a product by one.
     * @param id The ID of the product as a String.
     */
    private void reduceStock(final String id) {
        // Reduziert den Bestand um eins.
        ProductEntity product = getProductEntity(Long.valueOf(id));
        product.setAvailableStock(product.getAvailableStock() - 1);
    }

    /**
     * Retrieves the stock of a specific product from the database.
     *
     * @param productID The ID of the product.
     * @return The list of stock items for the specified product.
     */
    public List<Stock> getStockOfProduct(final String productID) {

        List<Stock> allStocksFromDB = getAllStocksFromDB();
        for (int i = allStocksFromDB.size() - 1; i >= 0; i--) {

            if (!Objects.equals(allStocksFromDB.get(i).getProdID(), productID)) {
                allStocksFromDB.remove(i);
            }
        }
        return allStocksFromDB;
    }

    /**
     * Checks if there is enough stock for Reservation.
     *
     * @param productID The ID of the product.
     * @param amount    The quantity to check.
     * @return True if there is enough stock
     */
    public boolean stockIsAvailable(final Long productID, final int amount) {

        List<Stock> stockOfProduct = getStockOfProduct(String.valueOf(productID));
        int availableStock = 0;

        for (Stock stock : stockOfProduct) {

            LOGGER.info(String.valueOf(stock.isReserved()));

            if (!stock.isReserved()) {
                availableStock++;
            }
            LOGGER.info(String.valueOf(availableStock));
        }
        return availableStock >= amount;
    }

    /**
     * Aborts a reservation by removing the reserved status.
     *
     * @param reservationID The ID of the reservation to be aborted.
     */
    public void abortReservation(final String reservationID) {

        List<Stock> allStocks = getAllStocksFromDB();
        for (Stock stock : allStocks) {
            // Stock Einträge verfügbar machen
            if (Objects.equals(stock.getReservedTo(), reservationID)) {
                stock.setReservedTo(null);
                stock.setReserved(false);
            }
        }
    }

    /**
     * Reserves products for a given reservation ID, product ID, and quantity.
     *
     * @param reservationID The ID of the reservation.
     * @param productID     The ID of the product.
     * @param amount        The quantity to reserve.
     */
    public void reserveProductsInDB(final Long reservationID, final String productID, final int amount) {

        List<Stock> stockOfProduct = getStockOfProduct(productID);
        if (stockIsAvailable(Long.valueOf(productID), amount)) {

            int reserved = 0;
            for (Stock stock : stockOfProduct) {
                // Reservierung in Stock eintragen
                if (!stock.isReserved() && reserved < amount) {
                    stock.setReserved(true);
                    stock.setReservedTo(String.valueOf(reservationID));
                    reserved++;
                }
            }
        } else {
            // Reservierungsitems verfügbar machen
            abortReservation(String.valueOf(reservationID));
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
     * Retrieves a list of all stock items from the database.
     *
     * @return The list of all stock items.
     */
    public List<Stock> getAllStocksFromDB() {
        Query query = em.createQuery("select t from " + Stock.class.getName() + " t", Stock.class);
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

    public ProductEntity getProductEntityById(Long productId) {
        ProductEntity productEntity = em.find(ProductEntity.class, productId);
        if (productEntity == null) {
            throw new IllegalArgumentException("Product with the ID " + productId + " was not found.");
        }
        return productEntity;
    }

    public void updateProductStock(ProductEntity productEntity, Integer quantity) {
        ProductEntity product = em.find(ProductEntity.class, productEntity.getId());
        if (product == null) {
            throw new IllegalArgumentException("Product not found with ID: " + productEntity.getId());
        }
        product.setReservedStock(product.getReservedStock() + quantity);
        product.setAvailableStock(product.getAvailableStock() - quantity);
    }

    public void saveReservation(ReservationEntity reservationEntity) {
        em.persist(reservationEntity);
    }
}