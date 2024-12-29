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

    @Transactional
    @Startup
    void init() {
        OrderEntity orderEntity = new OrderEntity();
        orderEntity.setUserId("info@tester.de");
        orderEntity.setReservationId(Long.valueOf("01"));
        orderEntity.setStatus("status");
        //orderItemEntity1
        OrderItemEntity orderItemEntity1 = new OrderItemEntity();
        orderItemEntity1.setProductId(Long.valueOf("789"));
        orderItemEntity1.setProductName("Nummer1");
        orderItemEntity1.setShortDescription("Description1");
        orderItemEntity1.setProductType("Type 2");
        orderItemEntity1.setProductPrice(10.33);
        orderItemEntity1.setQuantity(2);

        //orderItemEntity2
        OrderItemEntity orderItemEntity2 = new OrderItemEntity();
        orderItemEntity2.setProductId(Long.valueOf("234"));
        orderItemEntity2.setProductName("Nummer2");
        orderItemEntity2.setShortDescription("Description2");
        orderItemEntity2.setProductType("Type 2");
        orderItemEntity2.setProductPrice(11.55);
        orderItemEntity2.setQuantity(3);

        List<OrderItemEntity> orderItemEntities = new ArrayList<>();
        orderItemEntities.add(orderItemEntity1);
        orderItemEntities.add(orderItemEntity2);
        orderEntity.setOrderItemEntities(orderItemEntities);
        createOrder(orderEntity);
        LOGGER.info("ID:" + dbService.getAllOrderEntitiesFromDB("info@tester.de"));
    }

    /**
     * Persists a new order entity into the database.
     *
     * @param order the {@link OrderEntity} object to be persisted
     */
    public void createOrder(OrderEntity order) {
        em.persist(order);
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
