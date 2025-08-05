package com.excelr.fooddeliveryapp.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.excelr.fooddeliveryapp.enums.OrderStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderResponseDTO {

	private Long id;
	private Long customerId;
	private String userName;
	private Long restaurantId;
	private String restaurantName;
	private LocalDateTime orderDate;
	private Double totalAmount;
	private OrderStatus orderStatus;
	private String deliveryAddress;
	private List<OrderItemResponseDTO> items;
}
