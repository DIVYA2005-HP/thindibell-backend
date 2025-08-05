package com.excelr.fooddeliveryapp.entity;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
@Table(name="order_items")
public class OrderItem implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;


	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name="order_id", nullable = false)
	private Order order;  //Many orderItems in one order

	@ManyToOne(fetch=FetchType.LAZY)
	@JoinColumn(name="item_id" , nullable = false)
	private MenuItem menuItem; //Many OrderItems can reference the same menu item

	@Column(nullable = false)
	private Integer quantity;

	@Column(name = "price", nullable = false)
	private Double priceAtOrder;




}
