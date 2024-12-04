package edu.hm.dako.ecommerce;

public class BasketItem {
    private String productId;
    private String productName;
    private String productType;
    private String shortDescription;
    private double productPrice;
    private int quantity;

    // Getter and Setter for productId
    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    // Getter and Setter for productName
    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    // Getter and Setter for productType
    public String getProductType() {
        return productType;
    }

    public void setProductType(String productType) {
        this.productType = productType;
    }

    // Getter and Setter for shortDescription
    public String getShortDescription() {
        return shortDescription;
    }

    public void setShortDescription(String shortDescription) {
        this.shortDescription = shortDescription;
    }

    // Getter and Setter for productPrice
    public double getProductPrice() {
        return productPrice;
    }

    public void setProductPrice(double productPrice) {
        this.productPrice = productPrice;
    }

    // Getter and Setter for quantity
    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    @Override
    public String toString() {
        return "BasketItem{"
                + "productId='" + productId + '\''
                + ", productName='" + productName + '\''
                + ", productType='" + productType + '\''
                + ", shortDescription='" + shortDescription + '\''
                + ", productPrice=" + productPrice
                + ", quantity=" + quantity
                + '}';
    }
}

