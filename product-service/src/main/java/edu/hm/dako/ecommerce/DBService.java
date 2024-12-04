package edu.hm.dako.ecommerce;

import edu.hm.dako.model.Product;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;

import java.util.List;
import java.util.Objects;

import static edu.hm.dako.ecommerce.ProductService.LOGGER;

/**
 * Service class for interacting with the database to manage products, reservations and stocks.
 */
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
        productEntity.setStock(entity.getStock());
        em.persist(productEntity);
        if (productEntity.getStock() > 0) {
            createStock(productEntity.getStock(), productEntity.getId(), productEntity.getName());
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
        product.setStock(product.getStock() + 1);
    }

    /**
     * Reduces the stock of a product by one.
     * @param id The ID of the product as a String.
     */
    private void reduceStock(final String id) {
        // Reduziert den Bestand um eins.
        ProductEntity product = getProductEntity(Long.valueOf(id));
        product.setStock(product.getStock() - 1);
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
    public boolean stockIsAvailable(final String productID, final int amount) {

        List<Stock> stockOfProduct = getStockOfProduct(productID);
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
    public void reserveProductsInDB(final String reservationID, final String productID, final int amount) {

        List<Stock> stockOfProduct = getStockOfProduct(productID);
        if (stockIsAvailable(productID, amount)) {

            int reserved = 0;
            for (Stock stock : stockOfProduct) {
                // Reservierung in Stock eintragen
                if (!stock.isReserved() && reserved < amount) {
                    stock.setReserved(true);
                    stock.setReservedTo(reservationID);
                    reserved++;
                }
            }
        } else {
            // Reservierungsitems verfügbar machen
            abortReservation(reservationID);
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
}