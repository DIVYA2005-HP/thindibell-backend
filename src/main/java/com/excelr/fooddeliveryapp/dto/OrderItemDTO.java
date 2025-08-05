package com.excelr.fooddeliveryapp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderItemDTO {

	private Long Id;
	private MenuItemsDTO menuitem;
	private Integer quantity;
	private Double priceAtOrder;

}
