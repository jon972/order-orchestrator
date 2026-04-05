package com.example.orderservice.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public class OrderItemRequest {

    @NotBlank
    private String merchantId;

    @NotBlank
    private String productId;

    @Min(1)
    private int quantity;

    public OrderItemRequest() {}

    public OrderItemRequest(String merchantId, String productId, int quantity) {
        this.merchantId = merchantId;
        this.productId = productId;
        this.quantity = quantity;
    }

    public String getMerchantId() { return merchantId; }
    public void setMerchantId(String merchantId) { this.merchantId = merchantId; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}
