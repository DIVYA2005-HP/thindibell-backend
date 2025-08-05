package com.excelr.fooddeliveryapp.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;

import com.excelr.fooddeliveryapp.enums.OrderStatus;
import com.excelr.fooddeliveryapp.enums.PaymentStatus;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor

@Entity
@Table(name="orders")
public class Order {


	@Id
	@GeneratedValue(strategy =GenerationType.IDENTITY)
	//@SequenceGenerator(name="orders_gen",sequenceName = "orders_seq", allocationSize = 1)
	private Long id;

	@ManyToOne(fetch=FetchType.LAZY)
	@JoinColumn(name="customer_id", nullable = false)
	private User customer;    // Many orders placed by one customer

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name="restaurant_id",nullable = false)
	private Restaurant restaurant;    //Many orders in one restaurant

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="delivery_id")
	private User deliveryPerson;     //Many orders in one delivery person

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
	private OrderStatus orderStatus;

    @Column(name="order_time" , nullable = false)
    private LocalDateTime orderTime;

    @Column(name="total_price", nullable = false)
	private Double totalPrice;

	 @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
	 private List<OrderItem> items;//One order can have more items




	 @OneToOne(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
	 private DeliveryStatus deliveryStatus;

    @Column(name="delivery_address", nullable = false)
	 private String deliveryAddress;

	 @Column(name = "created_at",nullable =false, updatable = false)
	 @CreationTimestamp
	  private LocalDateTime createdAt;
	 
	 @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
	 private List<Payment> payments;

	 
	 @Enumerated(EnumType.STRING) 
	 @Column(name = "payment_status")
	 private PaymentStatus paymentStatus;


	 public void addOrderItem(OrderItem item) {
		    if (this.items == null) {
		        this.items = new ArrayList<>();
		    }
		    this.items.add(item);
		    item.setOrder(this); // ensure bidirectional mapping is set
		}


	 @PrePersist
	 protected void onCreate() {
	     if (createdAt == null) {
	         createdAt = LocalDateTime.now();
	     }
	     if (orderStatus == null) {
	         orderStatus = OrderStatus.PENDING;
	     }
	     if (paymentStatus == null) {
	         paymentStatus = PaymentStatus.PENDING;  // ✅ This line is missing
	     }
	 }





}
