package edu.hm.dako.ecommerce.Entity;

import jakarta.persistence.*;

/**
 * Represents a cart item entity in the database.
 * This class is mapped to a database table and stores information about
 * individual cart items, including their ID, name, and quantity.
 */
@Entity
public class CartItemEntity {

    @Id
    private Long itemId;

    private String name;

    private int amount;

    public CartItemEntity() {
    }

    public CartItemEntity(final Long id, final String name, final int amount) {
        this.itemId = id;
        this.name = name;
        this.amount = amount;
    }

    public Long getItemId() {
        return itemId;
    }

    public void setItemId(Long id) {
        this.itemId = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

}

