package edu.hm.dako.ecommerce;

import io.quarkus.runtime.Startup;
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

    /**
     * initializes default users such as admin and services at startup.
     */
    @Startup
    public void initializeDefaultUsersAtStartup() {
        //Creating default users for admin and services
        this.createUserEntity("admin@dako.com", HashUtil.getPasswordHash("admin"), 0);
        this.createUserEntity("order-service@dako.com", HashUtil.getPasswordHash("order-service"), 2);
        this.createUserEntity("product-service@dako.com", HashUtil.getPasswordHash("product-service"), 2);
        this.createUserEntity("checkout-service@dako.com", HashUtil.getPasswordHash("checkout-service"), 2);
    }

    /**
     * This method is used for the creation and persisting of an UserEntity in the database.
     *
     * @param email    the email provided.
     * @param password the hashed password provided.
     * @param role the user's role.
     * @return the newly created userEntity.
     */
    public UserEntity createUserEntity(final String email, final String password, final int role) {

        //creates new UserEntity
        UserEntity userEntity = new UserEntity();
        //sets login data
        userEntity.setEmail(email);
        userEntity.setPassword(password);
        //always sets the user role of newly registered user's to 1 (user).
        userEntity.setRole(role);
        em.persist(userEntity);
        return userEntity;
    }

    /**
     * This is a method to fetch a user entity from the database via id.
     *
     * @param email - used as identifier to fetch the user
     * @return UserEntity found for the given id
     */
    public UserEntity getUserEntity(final String email) {
        return em.find(UserEntity.class, email);
    }

    /**
     * This is a method to delete a user entity from the database.
     *
     * @param entity - the user entity that should be deleted
     */
    public void removeUserEntity(final UserEntity entity) {
        em.remove(entity);
    }

    /**
     * This is a method to fetch all user entities from the database.
     *
     * @return a List containing all user entities from the database
     */
    public List<UserEntity> getAllUserEntitiesFromDB() {
        Query query = em.createQuery("select t from " + UserEntity.class.getName() + " t", UserEntity.class);
        return query.getResultList();
    }

}