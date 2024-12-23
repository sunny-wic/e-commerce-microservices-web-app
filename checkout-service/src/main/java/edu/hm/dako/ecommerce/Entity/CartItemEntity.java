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
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String productId;

    private String name;

    private int amount;

    private double price;

    private String productType;

    private String shortDescription;

    public CartItemEntity() {
    }

    public CartItemEntity(final int id, final String name, final int amount) {
        this.id = id;
        this.name = name;
        this.amount = amount;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    public double setPrice(double price) {
        this.price = price;
        return price;
    }

    public double getPrice() {
        return price;
    }

    public String setProductId(String productId) {
        this.productId = productId;
        return productId;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductType(String productType) {
        this.productType = productType;
    }

    public String getProductType() {
        return productType;
    }

    public void setShortDescription(String shortDescription) {
        this.shortDescription = shortDescription;
    }

    public String getShortDescription() {
        return shortDescription;
    }
}

