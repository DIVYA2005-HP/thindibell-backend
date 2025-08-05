package com.excelr.fooddeliveryapp.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderRequestDTO {

	@NotNull(message = "Customer id is required for the order")
	private Long customerId;

	@NotNull(message = "Restaurant id is required for the order")
	private Long restaurantId;

	@NotBlank(message = "Delivery address is required")
	private String deliveryAddress;

	@Valid
	@NotEmpty(message = "Order must contain at least one item")
	private List<OrderItemRequestDTO> items;


}
