package edu.hm.dako.ecommerce;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/**
 * This class is used for representing a user in the database.
 */
@Entity
public class UserEntity {

    // The email used for logging in also serves as the user's ID
    @Id
    private String email;

    // The hashed password chosen by the user
    private String password;

    // The user's role
    // The value 0 is used for admin users
    // The value 1 is used for normal users
    // the value 2 is used for services
    private int role;

    /**
     * Returns the user's email address.
     * @return The email address.
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the user's email address.
     * @param email The email address to set.
     */
    void setEmail(final String email) {
        this.email = email;
    }

    /**
     * Returns the user's password.
     * @return The password.
     */
    String getPassword() {
        return password;
    }

    /**
     * Sets the user's password.
     * @param password The password to set.
     */
    void setPassword(final String password) {
        this.password = password;
    }

    /**
     * Returns the user's role.
     * @return The user role.
     */
    public int getRole() {
        return role;
    }

    /**
     * Sets the user's role.
     * @param role The role to set.
     */
    void setRole(final int role) {
        this.role = role;
    }
}
