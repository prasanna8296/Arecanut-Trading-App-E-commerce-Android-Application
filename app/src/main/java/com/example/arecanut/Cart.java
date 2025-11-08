package com.example.arecanut;

public class Cart {
    private String productId;
    private String category;
    private String sp1;
    private String quantity;
    private String sp2;
    private String price;




    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getSp1() {
        return sp1;
    }

    public void setSp1(String sp1) {
        this.sp1 = sp1;
    }

    public String getQuantity() {
        return quantity;
    }

    public void setQuantity(String quantity) {
        this.quantity = quantity;
    }

    public String getSp2() {
        return sp2;
    }

    public void setSp2(String sp2) {
        this.sp2 = sp2;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    private String imageUrl;

    // Constructor
    public Cart(String productId, String category, String sp1, String quantity, String sp2, String price, String imageUrl) {
        this.productId = productId;
        this.category = category;
        this.sp1 = sp1;
        this.quantity = quantity;
        this.sp2 = sp2;
        this.price = price;
        this.imageUrl = imageUrl;
    }

    // Getters and setters...
}

