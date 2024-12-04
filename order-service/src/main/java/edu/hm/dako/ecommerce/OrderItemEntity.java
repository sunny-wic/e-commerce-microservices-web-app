package edu.hm.dako.ecommerce;

import jakarta.persistence.*;

/**
 * Represents an item in an order.
 * This entity contains information about the product, such as its ID, name, type,
 * description, price, and quantity.
 */
@Entity
public class OrderItemEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    //@Column(name = "productId")
    private String productId;
    //@Column(name = "productName")
    private String productName;
    //@Column(name = "productType")
    private String productType;
    //@Column(name = "shortDescription")
    private String shortDescription;
    //@Column(name = "productPrice")
    private double productPrice;
    //@Column(name = "quantity")
    private int quantity;
    //@Column(name = "orderId")
    @ManyToOne
    private OrderEntity orderEntity;

    /**
     * default constructor.
     */
    public OrderItemEntity() {
    }

    public Long getId() {
        return id;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * Returns the order (OrderEntity) to which this item belongs.
     *
     * @return The associated order.
     */
    public OrderEntity getOrderEntity() {
        return orderEntity;
    }

    /**
     * Sets the order (OrderEntity) to which this item belongs.
     *
     * @param orderEntity The associated order.
     */
    public void setOrderEntity(final OrderEntity orderEntity) {
        this.orderEntity = orderEntity;
    }

    /**
     * Gets the product ID.
     *
     * @return the product ID.
     */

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

    /*public String getOrderId() {
        return orderId;
    }

    /**
     * Sets the order (OrderEntity) to which this item belongs.
     *
     * @param orderId associated order.
     */
    //public void setOrderId(final String orderId) {
    //this.orderId = orderId;
    //}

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
