package edu.hm.dako.ecommerce;

import edu.hm.dako.ecommerce.Entity.CartEntity;
import edu.hm.dako.ecommerce.Entity.CartItemEntity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import jakarta.transaction.Transactional;

import java.util.List;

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

    public CartEntity createCart(final CartEntity cart, String userId) throws IllegalArgumentException {
        // Überprüft, ob eine Cart für diesen Benutzer bereits existiert
        Query query = em.createQuery("SELECT c FROM CartEntity c WHERE c.userid = :userId", CartEntity.class);
        query.setParameter("userId", userId);
        List<CartEntity> existingCarts = query.getResultList();

        // Falls eine Cart existiert, wird dieser zurückgegeben
        if (!existingCarts.isEmpty()) {
            return existingCarts.get(0);
        }

        // Setze die Benutzer-ID und speichere die neue Cart
        cart.setUserid(userId);
        em.persist(cart);
        return cart;
    }

    /**
     * Retrieves all carts from the database.
     *
     * @return a {@link List} of {@link CartEntity} objects representing all carts stored in the database.
     * This method executes a JPQL query to fetch all entries of type {@link CartEntity}.
     */
    public List<CartEntity> getAllCartsFromDB() {
        Query query = em.createQuery("select t from " + CartEntity.class.getName() + " t", CartEntity.class);
        return query.getResultList();
    }

    /**
     * Retrieves all cart items from the database.
     *
     * @return a {@link List} of {@link CartItemEntity} objects representing all cart items stored in the database.
     * This method executes a JPQL query to fetch all entries of type {@link CartItemEntity}.
     */
    public List<CartItemEntity> getAllCartItemsFromDB() {
        Query query = em.createQuery("select t from " + CartItemEntity.class.getName() + " t", CartItemEntity.class);
        return query.getResultList();
    }

    /**
     * Retrieves a cart from the database by its ID.
     *
     * @param id the ID of the cart to retrieve.
     * @return a {@link CartEntity} object representing the cart with the specified ID.
     * @throws IllegalArgumentException if no cart with the specified ID is found in the database.
     * This method executes a JPQL query to fetch the cart with the given ID. If no result is found,
     * an {@link IllegalArgumentException} is thrown.
     */
    public CartEntity getCartFromDBById(final Long id) throws IllegalArgumentException {
        Query query = em.createQuery("select t from " + CartEntity.class.getName() + " t where t.id = :id", CartEntity.class);
        List<CartEntity> cartbyId = query.getResultList();
        if (cartbyId.isEmpty()) {
            throw new IllegalArgumentException("Cart with id " + id + " not found");
        }
        return cartbyId.getFirst();
    }

    /**
     * Retrieves a cart by its ID using the EntityManager's find method.
     *
     * @param id the ID of the cart to retrieve.
     * @return a {@link CartEntity} object representing the cart with the specified ID,
     *         or {@code null} if no cart with the given ID exists.
     * This method uses the {@code em.find} method to fetch a {@link CartEntity} by its primary key.
     */
    public CartEntity getCart(final Long id) {
        return em.find(CartEntity.class, id);
    }

    /**
     * Updates the given cart entity in the database.
     *
     * @param cart the {@link CartEntity} object to be updated.
     * This method uses the {@code em.merge} method to update the state of the provided cart entity
     * in the database. The method is annotated with {@link Transactional} to ensure the update
     * is performed within a transactional context.
     */
    @Transactional
    public void updateCart(CartEntity cart) {
        em.merge(cart);
    }

}

