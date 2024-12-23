package edu.hm.dako.ecommerce;

import edu.hm.dako.ecommerce.Entity.CartEntity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import jakarta.transaction.Transactional;
import java.util.List;
import static io.quarkus.arc.impl.UncaughtExceptions.LOGGER;

/**
 * This service can be used to interact with an in-memory relational database called H2.
 */
@Transactional
@ApplicationScoped
public class DBService {

    /**
     * The EntityManager is an interface defined by the Java Persistence API (JPA)
     * specification to interact with relational database. In our case it is used
     * to interact with the H2 in-memory database.
     */
    @Inject
    private EntityManager em;

    /**
     * Creates a new {@code CartEntity} for a specified user and saves it in the database.
     *
     * <p>This method assigns the provided user ID to the cart, persists the cart in the database,
     * and logs the creation event. The newly created cart, including its ID, is then returned.</p>
     *
     * @param cart   The {@code CartEntity} object to be created and persisted in the database.
     * @param userId The ID of the user to whom the cart belongs.
     * @return The newly created {@code CartEntity} with its assigned user ID and database-generated ID.
     * @throws IllegalArgumentException if the provided {@code CartEntity} is invalid or null.
     */
    public CartEntity createCart(final CartEntity cart, String userId) throws IllegalArgumentException {
        // sets the new user id for the cart
        cart.setUserid(userId);

        // saves the new Cart in the database
        em.persist(cart);
        LOGGER.info("New cart created for user: " + userId + " with cart ID: " + cart.getId());

        // Gebe die neu erstellte Cart zurück
        return cart;
    }

    /**
     * Retrieves a list of {@code CartEntity} objects associated with a specific user ID.
     *
     * <p>This method executes a query to fetch all carts from the database that belong
     * to the specified user. The query uses the user ID as a parameter to filter the results.</p>
     *
     * @param userId The ID of the user whose carts are to be retrieved.
     * @return A {@code List} of {@code CartEntity} objects associated with the specified user ID.
     *         If no carts are found, an empty list is returned.
     * @throws IllegalArgumentException if the provided {@code userId} is null or invalid.
     */
    public List<CartEntity> getCartsByUserId(final String userId) {
        Query query = em.createQuery("SELECT c FROM CartEntity c WHERE c.userid = :userId", CartEntity.class);
        query.setParameter("userId", userId);
        return query.getResultList();
    }

}

