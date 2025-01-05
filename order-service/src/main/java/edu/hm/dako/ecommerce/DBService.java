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
        //Order 1
        OrderEntity orderEntityOrder1 = new OrderEntity();
        orderEntityOrder1.setUserId("info@tester.de");
        orderEntityOrder1.setReservationId(Long.valueOf("01"));
        orderEntityOrder1.setStatus("status");
        //Order 1 orderItemEntity1
        OrderItemEntity orderItemEntity1 = new OrderItemEntity();
        orderItemEntity1.setProductId(Long.valueOf("789"));
        orderItemEntity1.setProductName("Nummer1");
        orderItemEntity1.setShortDescription("Description1");
        orderItemEntity1.setProductType("Type 1");
        orderItemEntity1.setProductPrice(10.33);
        orderItemEntity1.setQuantity(2);

        //Order 1 orderItemEntity2
        OrderItemEntity orderItemEntity2 = new OrderItemEntity();
        orderItemEntity2.setProductId(Long.valueOf("234"));
        orderItemEntity2.setProductName("Nummer2");
        orderItemEntity2.setShortDescription("Description2");
        orderItemEntity2.setProductType("Type 2");
        orderItemEntity2.setProductPrice(11.55);
        orderItemEntity2.setQuantity(3);

        List<OrderItemEntity> orderItemEntitiesOrder1 = new ArrayList<>();
        orderItemEntitiesOrder1.add(orderItemEntity1);
        orderItemEntitiesOrder1.add(orderItemEntity2);
        orderEntityOrder1.setOrderItemEntities(orderItemEntitiesOrder1);
        createOrder(orderEntityOrder1);
        LOGGER.info("ID:" + dbService.getAllOrderEntitiesFromDB("info@tester.de"));

        //Order 2
        OrderEntity orderEntityOrder2 = new OrderEntity();
        orderEntityOrder2.setUserId("info@tester.de");
        orderEntityOrder2.setReservationId(Long.valueOf("02"));
        orderEntityOrder2.setStatus("status2");
        //Order 2 orderItemEntity1
        OrderItemEntity orderItemEntity1Order2 = new OrderItemEntity();
        orderItemEntity1Order2.setProductId(Long.valueOf("103"));
        orderItemEntity1Order2.setProductName("Nummer3");
        orderItemEntity1Order2.setShortDescription("Description3");
        orderItemEntity1Order2.setProductType("Type 3");
        orderItemEntity1Order2.setProductPrice(5.55);
        orderItemEntity1Order2.setQuantity(22);

        //Order 2 orderItemEntity2
        OrderItemEntity orderItemEntity2Order2 = new OrderItemEntity();
        orderItemEntity2Order2.setProductId(Long.valueOf("108"));
        orderItemEntity2Order2.setProductName("Nummer4");
        orderItemEntity2Order2.setShortDescription("Description4");
        orderItemEntity2Order2.setProductType("Type 4");
        orderItemEntity2Order2.setProductPrice(2.99);
        orderItemEntity2Order2.setQuantity(1);

        List<OrderItemEntity> orderItemEntitiesOrder2 = new ArrayList<>();
        orderItemEntitiesOrder2.add(orderItemEntity1Order2);
        orderItemEntitiesOrder2.add(orderItemEntity2Order2);
        orderEntityOrder2.setOrderItemEntities(orderItemEntitiesOrder2);
        createOrder(orderEntityOrder2);
        LOGGER.info("ID:" + dbService.getAllOrderEntitiesFromDB("info@tester.de"));
    }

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
