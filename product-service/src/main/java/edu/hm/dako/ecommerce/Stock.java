package edu.hm.dako.ecommerce;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;

/**
 * Representing the stock of a product item in the database.
 */
@Entity
public class Stock {

    private Long id;
    private String name;
    private Long prodID;
    private boolean reserved;
    private Long reservedTo;
    private Integer quantity;

    /**
     * Gets the ID of the stock.
     *
     * @return The ID of the stock.
     */
    @Id
    @SequenceGenerator(name = "stockSeq", sequenceName = "stock_id_seq", allocationSize = 1, initialValue = 1)
    @GeneratedValue(generator = "stockSeq")
    public Long getId() {
        return id;
    }

    /**
     * Sets the ID of the stock.
     *
     * @param id The ID to be set.
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * Gets the name associated with the stock.
     *
     * @return The name of the stock.
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name associated with the stock.
     *
     * @param name The name to be set.
     */
    public void setName(final String name) {
        this.name = name;
    }

    /**
     * Gets the product ID associated with the stock.
     *
     * @return The product ID.
     */
    public Long getProdID() {
        return prodID;
    }

    /**
     * Sets the product ID associated with the stock.
     *
     * @param prodID The product ID to be set.
     */
    public void setProdID(final Long prodID) {
        this.prodID = prodID;
    }

    /**
     * Checks if the stock is reserved.
     *
     * @return True if the stock is reserved, false otherwise.
     */
    public boolean isReserved() {
        return reserved;
    }

    /**
     * Sets the reserved status of the stock.
     *
     * @param reserved True if the stock is reserved, false otherwise.
     */
    public void setReserved(final boolean reserved) {
        this.reserved = reserved;
    }

    /**
     * Gets the reservation ID to which the stock is reserved.
     *
     * @return The reservation ID.
     */
    public Long getReservedTo() {
        return reservedTo;
    }

    /**
     * Sets the reservation ID to which the stock is reserved.
     *
     * @param reservedTo The reservation ID to be set.
     */
    public void setReservedTo(final Long reservedTo) {
        this.reservedTo = reservedTo;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
