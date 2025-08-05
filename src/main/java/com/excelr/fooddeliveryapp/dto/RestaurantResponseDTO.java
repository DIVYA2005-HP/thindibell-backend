package com.excelr.fooddeliveryapp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RestaurantResponseDTO {

	private Long id;

	private String name;

	private String location;

	private Long ownerId;

	private String description;

	private String ownerName;
}
