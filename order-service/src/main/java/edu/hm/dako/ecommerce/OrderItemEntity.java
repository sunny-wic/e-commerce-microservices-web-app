package edu.hm.dako.ecommerce;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/**
 * Represents an item in an order.
 * This entity contains information about the product, such as its ID, name, type,
 * description, price, and quantity.
 */
@Entity
public class OrderItemEntity {

    private String productId;
    private String productName;
    private String productType;
    private String shortDescription;
    private double productPrice;
    private int quantity;

    /**
     * Constructs an OrderItemEntity with the specified details.
     *
     * @param productId        the unique identifier of the product.
     * @param productName      the name of the product.
     * @param productType      the type/category of the product.
     * @param shortDescription a brief description of the product.
     * @param productPrice     the price of the product.
     * @param quantity         the quantity of the product in the order.
     */
    public OrderItemEntity(final String productId, final String productName, final String productType,
                           final String shortDescription, final double productPrice, final int quantity) {
        this.productId = productId;
        this.productName = productName;
        this.productType = productType;
        this.shortDescription = shortDescription;
        this.productPrice = productPrice;
        this.quantity = quantity;
    }

    /**
     * Gets the product ID.
     *
     * @return the product ID.
     */
    @Id
    public String getProductId() {
        return productId;
    }

    /**
     * Sets the product ID.
     *
     * @param productId the unique identifier of the product.
     */
    public void setProductId(final String productId) {
        this.productId = productId;
    }

    /**
     * Gets the product name.
     *
     * @return the product name.
     */
    public String getProductName() {
        return productName;
    }

    /**
     * Sets the product name.
     *
     * @param productName the name of the product.
     */
    public void setProductName(final String productName) {
        this.productName = productName;
    }

    /**
     * Gets the product type.
     *
     * @return the product type or category.
     */
    public String getProductType() {
        return productType;
    }

    /**
     * Sets the product type.
     *
     * @param productType the type/category of the product.
     */
    public void setProductType(final String productType) {
        this.productType = productType;
    }

    /**
     * Gets the short description of the product.
     *
     * @return the short description of the product.
     */
    public String getShortDescription() {
        return shortDescription;
    }

    /**
     * Sets the short description of the product.
     *
     * @param shortDescription a brief description of the product.
     */
    public void setShortDescription(final String shortDescription) {
        this.shortDescription = shortDescription;
    }

    /**
     * Gets the product price.
     *
     * @return the price of the product.
     */
    public double getProductPrice() {
        return productPrice;
    }

    /**
     * Sets the product price.
     *
     * @param productPrice the price of the product.
     */
    public void setProductPrice(final double productPrice) {
        this.productPrice = productPrice;
    }

    /**
     * Gets the quantity of the product in the order.
     *
     * @return the quantity of the product.
     */
    public int getQuantity() {
        return quantity;
    }

    /**
     * Sets the quantity of the product in the order.
     *
     * @param quantity the quantity of the product.
     */
    public void setQuantity(final int quantity) {
        this.quantity = quantity;
    }

    /**
     * Returns a string representation of the OrderItemEntity object.
     * The representation includes productId, productName, productType,
     * shortDescription, productPrice, and quantity.
     *
     * @return a string representation of the object.
     */
    @Override
    public String toString() {
        return "OrderItemEntity{"
                + "productId=" + productId
                + ", productName=" + productName
                + ", productType=" + productType
                + ", shortDescription=" + shortDescription
                + ", productPrice=" + productPrice
                + ", quantity=" + quantity
                + "}";
    }
}
