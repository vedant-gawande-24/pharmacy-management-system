package com.pharmacy.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class SaleDto {
    private String customerName;
    private String paymentMethod = "CASH";
    private BigDecimal discount = BigDecimal.ZERO;
    private List<Long> productIds = new ArrayList<>();
    private List<Integer> quantities = new ArrayList<>();

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public BigDecimal getDiscount() { return discount; }
    public void setDiscount(BigDecimal discount) { this.discount = discount; }
    public List<Long> getProductIds() { return productIds; }
    public void setProductIds(List<Long> productIds) { this.productIds = productIds; }
    public List<Integer> getQuantities() { return quantities; }
    public void setQuantities(List<Integer> quantities) { this.quantities = quantities; }
}
