package edu.hm.dako.ecommerce;

import jakarta.persistence.*;

@Embeddable
public class ReservationProductItems {
    private Long productId;
    private Integer quantity;

    public Long getProductId() {
        return this.productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Integer getQuantity() {
        return this.quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
