package edu.hm.dako.ecommerce;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;

/**
 * Representing a product in the database.
 */
@Entity
public class ProductEntity {

    @Id
    @SequenceGenerator(name = "Seq", sequenceName = "id_seq", allocationSize = 1, initialValue = 1)
    @GeneratedValue(generator = "Seq")
    private Long id;
    private String name;
    private Double price;
    private String shortDescription;
    private String description;
    private String productType;
    private Integer availableStock;

    /**
     * Gets the ID of the product.
     *
     * @return The ID of the product.
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the ID of the product.
     *
     * @param id The ID to be set.
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * Gets the name of the product.
     *
     * @return The name of the product.
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of the product.
     *
     * @param name The name to be set.
     */
    public void setName(final String name) {
        this.name = name;
    }

    /**
     * Gets the price of the product.
     *
     * @return The price of the product.
     */
    public Double getPrice() {
        return price;
    }

    /**
     * Sets the price of the product.
     *
     * @param price The price to be set.
     */
    public void setPrice(final double price) {
        this.price = price;
    }

    /**
     * Gets the short description of the product.
     *
     * @return The short description of the product.
     */
    public String getShortDescription() {
        return shortDescription;
    }

    /**
     * Sets the short description of the product.
     *
     * @param shortDescription The short description to be set.
     */
    public void setShortDescription(final String shortDescription) {
        this.shortDescription = shortDescription;
    }

    /**
     * Gets the detailed description of the product.
     *
     * @return The detailed description of the product.
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the detailed description of the product.
     *
     * @param description The detailed description to be set.
     */
    public void setDescription(final String description) {
        this.description = description;
    }

    /**
     * Gets the available stock of the product.
     *
     * @return The available stock of the product.
     */
    public Integer getAvailableStock() {
        return availableStock;
    }

    /**
     * Sets the available stock of the product.
     *
     * @param availableStock The stock to be set.
     */
    public void setAvailableStock(final int availableStock) {
        this.availableStock = availableStock;
    }

    /**
     * Gets the product type of the product.
     *
     * @return The product type of the product.
     */
    public String getProductType() {
        return productType;
    }

    /**
     * Sets the product type of the product.
     *
     * @param productType The product type to be set.
     */
    public void setProductType(final String productType) {
        this.productType = productType;
    }

}
