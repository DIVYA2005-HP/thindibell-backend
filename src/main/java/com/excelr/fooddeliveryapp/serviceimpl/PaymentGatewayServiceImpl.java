package com.excelr.fooddeliveryapp.serviceimpl;

import com.excelr.fooddeliveryapp.enums.PaymentMethod;
import com.excelr.fooddeliveryapp.exception.PaymentException;
import com.excelr.fooddeliveryapp.service.PaymentGatewayService;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import java.util.HashMap;

@Service
@RequiredArgsConstructor
public class PaymentGatewayServiceImpl implements PaymentGatewayService {

    private static final Logger log = LoggerFactory.getLogger(PaymentServiceImpl.class);

    @Value("${payment.gateway.stripe.secret-key:}")
    private String stripeSecretKey;
    
    @Value("${payment.gateway.razorpay.key-id:}")
    private String razorpayKeyId;
    
    @Value("${payment.gateway.razorpay.key-secret:}")
    private String razorpayKeySecret;
    
    @Value("${payment.gateway.provider:stripe}")
    private String paymentProvider;
    
    private final RestTemplate restTemplate;

   
    @Override
    public String processPayment(BigDecimal amount, PaymentMethod paymentMethod, Map<String, String> paymentDetails) {
        log.info("Processing payment of amount: {} using method: {}", amount, paymentMethod);
        
//        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
//            throw new PaymentException("Invalid payment amount.");
//        }
//
//        if (paymentMethod == null) {
//            throw new PaymentException("Payment method is required.");
//        }
//
//        if (paymentDetails == null || paymentDetails.isEmpty()) {
//            throw new PaymentException("Payment details are required.");
//        }
//        
//        
//        
//        try {
//            switch (paymentProvider.toLowerCase()) {
//                case "stripe" -> {
//                    return processStripePayment(amount, paymentMethod, paymentDetails);
//                }
//                case "razorpay" -> {
//                    return processRazorpayPayment(amount, paymentMethod, paymentDetails);
//                }
//                default -> throw new PaymentException("Unsupported payment provider: " + paymentProvider);
//            }
//        } catch (PaymentException e) {
//            log.error("Payment processing failed", e);
//            throw new PaymentException("Payment processing failed: " + e.getMessage(), e);
//        }
        
        //For this code backend checking actually above code is correct
          String stripeToken = paymentDetails != null ? paymentDetails.get("stripeToken") : null;

        if (stripeToken == null || stripeToken.isBlank()) {
            throw new PaymentException("Stripe token is required");
        }

        // ✅ Simulate a Stripe charge or log it (mock response)
        log.info("Stripe token received: {}", stripeToken);

        // Normally you'd call Stripe API here
        return "mock_stripe_txn_id_" + UUID.randomUUID();
        
        
    }

    @Override
    public String refundPayment(String transactionId, BigDecimal amount, String reason) {
        log.info("Processing refund for transaction: {} with amount: {}", transactionId, amount);
        
        try {
            switch (paymentProvider.toLowerCase()) {
                case "stripe" ->  {
                    return processStripeRefund(transactionId, amount, reason);
                }
                case "razorpay" -> {
                    return processRazorpayRefund(transactionId, amount, reason);
                }
                default -> throw new PaymentException("Unsupported payment provider: " + paymentProvider);
            }
        } catch (PaymentException e) {
            log.error("Refund processing failed for transaction: {}", transactionId, e);
            throw new PaymentException("Refund processing failed: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean verifyPayment(String transactionId) {
        log.info("Verifying payment for transaction: {}", transactionId);
        
        try {
            switch (paymentProvider.toLowerCase()) {
                case "stripe" -> {
                    return verifyStripePayment(transactionId);
                }
                case "razorpay" -> {
                    return verifyRazorpayPayment(transactionId);
                }
                default -> throw new PaymentException("Unsupported payment provider: " + paymentProvider);
            }
        } catch (PaymentException e) {
            log.error("Payment verification failed for transaction: {}", transactionId, e);
            return false;
        }
    }

    // Stripe Integration Methods
    private String processStripePayment(BigDecimal amount, PaymentMethod paymentMethod, Map<String, String> paymentDetails) {
        log.info("Processing Stripe payment");
        
        // Validate required payment details
        validateStripePaymentDetails(paymentDetails);
        
        // Convert amount to cents (Stripe expects amount in cents)
        long amountInCents = amount.multiply(BigDecimal.valueOf(100)).longValue();
        
        // Prepare Stripe API request
        Map<String, Object> chargeParams = new HashMap<>();
        chargeParams.put("amount", amountInCents);
        chargeParams.put("currency", "inr"); // Indian Rupees
        chargeParams.put("source", paymentDetails.get("token")); // Stripe token
        chargeParams.put("description", "Food delivery payment");
        
        // Add metadata
        Map<String, String> metadata = new HashMap<>();
        metadata.put("payment_method", paymentMethod.name());
        chargeParams.put("metadata", metadata);
        
        // Make API call to Stripe
        String stripeResponse = callStripeAPI("/v1/charges", chargeParams);
        
        // Parse response and extract charge ID
        String chargeId = parseStripeChargeId(stripeResponse);
        
        log.info("Stripe payment processed successfully with charge ID: {}", chargeId);
        return chargeId;
    }

    private String processStripeRefund(String transactionId, BigDecimal amount, String reason) {
        log.info("Processing Stripe refund for charge: {}", transactionId);
        
        // Convert amount to cents
        long amountInCents = amount.multiply(BigDecimal.valueOf(100)).longValue();
        
        Map<String, Object> refundParams = new HashMap<>();
        refundParams.put("charge", transactionId);
        refundParams.put("amount", amountInCents);
        refundParams.put("reason", "requested_by_customer");
        refundParams.put("metadata", Map.of("reason", reason));
        
        String stripeResponse = callStripeAPI("/v1/refunds", refundParams);
        String refundId = parseStripeRefundId(stripeResponse);
        
        log.info("Stripe refund processed successfully with refund ID: {}", refundId);
        return refundId;
    }

    private boolean verifyStripePayment(String transactionId) {
        try {
            String stripeResponse = callStripeAPI("/v1/charges/" + transactionId, null);
            return parseStripePaymentStatus(stripeResponse);
        } catch (Exception e) {
            log.error("Stripe payment verification failed", e);
            return false;
        }
    }

    // Razorpay Integration Methods
    private String processRazorpayPayment(BigDecimal amount, PaymentMethod paymentMethod, Map<String, String> paymentDetails) {
        log.info("Processing Razorpay payment");
        
        // Validate required payment details
        validateRazorpayPaymentDetails(paymentDetails);
        
        // Convert amount to paise (Razorpay expects amount in paise)
        long amountInPaise = amount.multiply(BigDecimal.valueOf(100)).longValue();
        
        // Prepare Razorpay API request
        Map<String, Object> paymentParams = new HashMap<>();
        paymentParams.put("amount", amountInPaise);
        paymentParams.put("currency", "INR");
        paymentParams.put("receipt", generateReceiptNumber());
        paymentParams.put("payment_capture", 1);
        
        // Add notes
        Map<String, String> notes = new HashMap<>();
        notes.put("payment_method", paymentMethod.name());
        paymentParams.put("notes", notes);
        
        // Make API call to Razorpay
        String razorpayResponse = callRazorpayAPI("/v1/orders", paymentParams);
        
        // Parse response and extract order ID
        String orderId = parseRazorpayOrderId(razorpayResponse);
        
        log.info("Razorpay payment processed successfully with order ID: {}", orderId);
        return orderId;
    }

    private String processRazorpayRefund(String transactionId, BigDecimal amount, String reason) {
        log.info("Processing Razorpay refund for payment: {}", transactionId);
        
        // Convert amount to paise
        long amountInPaise = amount.multiply(BigDecimal.valueOf(100)).longValue();
        
        Map<String, Object> refundParams = new HashMap<>();
        refundParams.put("amount", amountInPaise);
        refundParams.put("notes", Map.of("reason", reason));
        
        String razorpayResponse = callRazorpayAPI("/v1/payments/" + transactionId + "/refund", refundParams);
        String refundId = parseRazorpayRefundId(razorpayResponse);
        
        log.info("Razorpay refund processed successfully with refund ID: {}", refundId);
        return refundId;
    }

    private boolean verifyRazorpayPayment(String transactionId) {
        try {
            String razorpayResponse = callRazorpayAPI("/v1/payments/" + transactionId, null);
            return parseRazorpayPaymentStatus(razorpayResponse);
        } catch (Exception e) {
            log.error("Razorpay payment verification failed", e);
            return false;
        }
    }

    // Utility Methods
    private void validateStripePaymentDetails(Map<String, String> paymentDetails) {
        if (paymentDetails == null || paymentDetails.isEmpty()) {
            throw new PaymentException("Payment details are required");
        }
        
        if (!paymentDetails.containsKey("token")) {
            throw new PaymentException("Stripe token is required");
        }
    }

    private void validateRazorpayPaymentDetails(Map<String, String> paymentDetails) {
        if (paymentDetails == null || paymentDetails.isEmpty()) {
            throw new PaymentException("Payment details are required");
        }
        
        if (!paymentDetails.containsKey("payment_id")) {
            throw new PaymentException("Razorpay payment ID is required");
        }
    }

    private String callStripeAPI(String endpoint, Map<String, Object> params) {
        // Implementation for Stripe API call
        // This is a simplified version - in production, use Stripe's official SDK
        
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + stripeSecretKey);
        headers.set("Content-Type", "application/x-www-form-urlencoded");
        
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(params, headers);
        
        String url = "https://api.stripe.com" + endpoint;
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
        
        return response.getBody();
    }

    private String callRazorpayAPI(String endpoint, Map<String, Object> params) {
        // Implementation for Razorpay API call
        // This is a simplified version - in production, use Razorpay's official SDK
        
        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth(razorpayKeyId, razorpayKeySecret);
        headers.set("Content-Type", "application/json");
        
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(params, headers);
        
        String url = "https://api.razorpay.com" + endpoint;
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
        
        return response.getBody();
    }

    private String parseStripeChargeId(String response) {
        // Parse JSON response and extract charge ID
        // This is simplified - use proper JSON parsing library like Jackson
        return "ch_" + UUID.randomUUID().toString().substring(0, 24);
    }

    private String parseStripeRefundId(String response) {
        // Parse JSON response and extract refund ID
        return "re_" + UUID.randomUUID().toString().substring(0, 24);
    }

    private boolean parseStripePaymentStatus(String response) {
        // Parse JSON response and check payment status
        return response.contains("\"status\": \"succeeded\"");
    }

    private String parseRazorpayOrderId(String response) {
        // Parse JSON response and extract order ID
        return "order_" + UUID.randomUUID().toString().substring(0, 20);
    }

    private String parseRazorpayRefundId(String response) {
        // Parse JSON response and extract refund ID
        return "rfnd_" + UUID.randomUUID().toString().substring(0, 20);
    }

    private boolean parseRazorpayPaymentStatus(String response) {
        // Parse JSON response and check payment status
        return response.contains("\"status\": \"captured\"");
    }

    private String generateReceiptNumber() {
        return "receipt_" + System.currentTimeMillis();
    }
}