package com.excelr.fooddeliveryapp.dto;

import java.util.Map;

import com.excelr.fooddeliveryapp.enums.PaymentMethod;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class PaymentRequestDTO {
    
    @NotNull(message = "Order ID is required")
    @Positive(message = "Order ID must be positive")
    private Long orderId;
    
    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;
    
    
    
    private Map<String, String> paymentDetails; // For card details, UPI ID, etc.

//    public Long getOrderId() {
//        return orderId;
//    }
//
//    public void setOrderId(Long orderId) {
//        this.orderId = orderId;
//    }
//
//    public PaymentMethod getPaymentMethod() {
//        return paymentMethod;
//    }
//
//    public void setPaymentMethod(PaymentMethod paymentMethod) {
//        this.paymentMethod = paymentMethod;
//    }
//
//    public Map<String, String> getPaymentDetails() {
//        return paymentDetails;
//    }
//
//    public void setPaymentDetails(Map<String, String> paymentDetails) {
//        this.paymentDetails = paymentDetails;
//    }

    
}
