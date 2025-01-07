package edu.hm.dako.ecommerce;

import io.quarkus.runtime.Startup;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import jakarta.transaction.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * Service class for interacting with the H2 in-memory relational database.
 * Provides methods to create, retrieve, and delete {@link OrderEntity} objects.
 */
@Transactional
@ApplicationScoped
public class DBService {
    private static final Logger LOGGER = Logger.getLogger(DBService.class.getName());
    /**
     * The EntityManager is used to interact with the relational database.
     * In this case, it interacts with the H2 in-memory database.
     */
    @Inject
    private EntityManager em;
    @Inject
    private DBService dbService;

    /**
     * Persists a new order entity into the database.
     *
     * @param orderEntity the {@link OrderEntity} object to be persisted
     */
    public void createOrder(final OrderEntity orderEntity) {
        em.persist(orderEntity);
        LOGGER.info("OrderEntity saved with ID: " + orderEntity.getOrderId());
    }

    /**
     * Retrieves an order entity by its ID.
     *
     * @param orderId the ID of the order to be retrieved
     * @return the {@link OrderEntity} object with the given ID, or {@code null} if not found
     */
    public OrderEntity getOrderById(final Long orderId) {
        return em.find(OrderEntity.class, orderId);
    }

    /**
     * Removes an order entity by its ID.
     * First retrieves the order entity and then deletes it from the database.
     *
     * @param orderId the ID of the order to be removed
     */
    public void removeOrderEntityById(final Long orderId) {
        em.remove(getOrderById(orderId));
    }

    /**
     * Retrieves all order entities associated with a specific user ID.
     *
     * @param userId the ID of the user whose orders are to be retrieved
     * @return a list of {@link OrderEntity} objects associated with the user ID
     */
    public List<OrderEntity> getAllOrderEntitiesFromDB(final String userId) {
        Query query = em.createQuery("select t from " + OrderEntity.class.getName()
                + " t where t.userId = :userId", OrderEntity.class);
        query.setParameter("userId", userId);
        return query.getResultList();
    }
}
