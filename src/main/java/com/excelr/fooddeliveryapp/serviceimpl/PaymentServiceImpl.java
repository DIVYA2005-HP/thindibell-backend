package com.excelr.fooddeliveryapp.serviceimpl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.excelr.fooddeliveryapp.dto.PaymentRequestDTO;
import com.excelr.fooddeliveryapp.dto.PaymentResponseDTO;
import com.excelr.fooddeliveryapp.dto.PaymentStatusDTO;
import com.excelr.fooddeliveryapp.entity.Order;
import com.excelr.fooddeliveryapp.entity.Payment;
import com.excelr.fooddeliveryapp.entity.User;
import com.excelr.fooddeliveryapp.enums.PaymentStatus;
import com.excelr.fooddeliveryapp.exception.PaymentException;
import com.excelr.fooddeliveryapp.exception.ResourceNotFoundException;
import com.excelr.fooddeliveryapp.repository.OrdersRepository;
import com.excelr.fooddeliveryapp.repository.PaymentRepository;
import com.excelr.fooddeliveryapp.repository.UserRepository;
import com.excelr.fooddeliveryapp.service.PaymentGatewayService;
import com.excelr.fooddeliveryapp.service.PaymentService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentServiceImpl.class);

    private final PaymentRepository paymentRepository;
    private final OrdersRepository orderRepository;
    private final UserRepository userRepository;
    private final PaymentGatewayService paymentGatewayService;

    @Override
    @Transactional
    public PaymentResponseDTO createPayment(PaymentRequestDTO paymentRequestDTO) {
        log.info("Creating payment for order ID: {}", paymentRequestDTO.getOrderId());

        // Validate order exists
        Order order = orderRepository.findById(paymentRequestDTO.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found with ID: " + paymentRequestDTO.getOrderId()));

        // Get current user
        User currentUser = getCurrentUser1();

        // Validate user is the order owner
        if (!order.getCustomer().getId().equals(currentUser.getId())) {
            throw new PaymentException("User not authorized to make payment for this order");
        }

        // Create payment entity
        Payment payment = Payment.builder()
                .order(order)
                .user(currentUser)
                .amount(BigDecimal.valueOf(order.getTotalPrice()))
                .paymentMethod(paymentRequestDTO.getPaymentMethod())
                .status(PaymentStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        Payment savedPayment = paymentRepository.save(payment);

        return mapToResponseDTO(savedPayment);
    }

    // ✅ KEEP ONLY THIS getCurrentUser() method
    private User getCurrentUser1() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userRepository.findByEmail(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
    }


    @Override
    @Transactional
    public PaymentResponseDTO processPayment(Long paymentId, PaymentRequestDTO paymentRequestDTO) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with ID: " + paymentId));

        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new PaymentException("Payment is not in pending status");
        }

        try {
            String transactionId = paymentGatewayService.processPayment(
                    payment.getAmount(),
                    paymentRequestDTO.getPaymentMethod(),
                    paymentRequestDTO.getPaymentDetails());

            payment.setStatus(PaymentStatus.COMPLETED);
            payment.setTransactionId(transactionId);
            payment.setCompletedAt(LocalDateTime.now());

            // Update the related order's payment status
            Long orderId = payment.getOrder().getId(); // assuming payment has a mapped order
            Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));

            order.setPaymentStatus(PaymentStatus.COMPLETED);
            orderRepository.save(order);

            Payment updatedPayment = paymentRepository.save(payment);
            return mapToResponseDTO(updatedPayment);

        } catch (Exception e) {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setFailureReason(e.getMessage());
            paymentRepository.save(payment);

            throw new PaymentException("Payment processing failed: " + e.getMessage());
        }
    }


    @Override
    public PaymentStatusDTO getPaymentStatus(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with ID: " + paymentId));

        PaymentStatusDTO dto = new PaymentStatusDTO();
        dto.setPaymentId(payment.getId());
        dto.setStatus(payment.getStatus());
        dto.setTransactionId(payment.getTransactionId());
        dto.setAmount(payment.getAmount());
        dto.setCreatedAt(payment.getCreatedAt());
        dto.setCompletedAt(payment.getCompletedAt());
        dto.setFailureReason(payment.getFailureReason());

        return dto;
    }

    @Override
    public PaymentResponseDTO getPaymentById(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with ID: " + paymentId));

        return mapToResponseDTO(payment);
    }

    @Override
    public List<PaymentResponseDTO> getPaymentsByOrder(Long orderId) {
        List<Payment> payments = paymentRepository.findByOrderId(orderId);
        return payments.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<PaymentResponseDTO> getPaymentsByUser(Long userId) {
        List<Payment> payments = paymentRepository.findByUserId(userId);
        return payments.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public PaymentResponseDTO refundPayment(Long paymentId, String reason) {
        //log.info("Processing refund for payment ID: {}", paymentId);

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with ID: " + paymentId));

        // Validate payment is completed
        if (payment.getStatus() != PaymentStatus.COMPLETED) {
            throw new PaymentException("Only completed payments can be refunded");
        }

        try {
            // Process refund through gateway
            String refundTransactionId = paymentGatewayService.refundPayment(
                    payment.getTransactionId(),
                    payment.getAmount(),
                    reason);

            // Update payment status
            payment.setStatus(PaymentStatus.REFUNDED);
            payment.setRefundTransactionId(refundTransactionId);
            payment.setRefundedAt(LocalDateTime.now());
            payment.setRefundReason(reason);

            Payment updatedPayment = paymentRepository.save(payment);

           log.info("Payment refunded successfully with refund transaction ID: {}", refundTransactionId);
            return mapToResponseDTO(updatedPayment);

        } catch (Exception e) {
         
            throw new PaymentException("Refund processing failed: " + e.getMessage()); 
        }
        
    }

    @Override
    @Transactional
    public PaymentResponseDTO cancelPayment(Long paymentId) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with ID: " + paymentId));

        // Validate payment is in pending status
        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new PaymentException("Only pending payments can be cancelled");
        }

        payment.setStatus(PaymentStatus.CANCELLED);
        payment.setCancelledAt(LocalDateTime.now());

        Payment updatedPayment = paymentRepository.save(payment);

        return mapToResponseDTO(updatedPayment);
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();

        return userRepository.findByEmail(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found."));
    }

    private PaymentResponseDTO mapToResponseDTO(Payment payment) {
        PaymentResponseDTO dto = new PaymentResponseDTO();
        dto.setId(payment.getId());
        dto.setOrderId(payment.getOrder().getId());
        dto.setUserId(payment.getUser().getId());
        dto.setAmount(payment.getAmount());
        dto.setPaymentMethod(payment.getPaymentMethod());
        dto.setStatus(payment.getStatus());
        dto.setTransactionId(payment.getTransactionId());
        dto.setCreatedAt(payment.getCreatedAt());
        dto.setCompletedAt(payment.getCompletedAt());
        dto.setCancelledAt(payment.getCancelledAt());
        dto.setRefundedAt(payment.getRefundedAt());
        dto.setRefundTransactionId(payment.getRefundTransactionId());
        dto.setRefundReason(payment.getRefundReason());
        dto.setFailureReason(payment.getFailureReason());
        return dto;
    }

}
