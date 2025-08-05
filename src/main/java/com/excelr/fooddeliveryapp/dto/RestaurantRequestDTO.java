package com.excelr.fooddeliveryapp.dto;

import com.excelr.fooddeliveryapp.entity.User;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RestaurantRequestDTO {


	@NotBlank(message = "Restaurant name is required")
	private String name;

	@NotBlank(message = "Location is required")
	private String location;


	private String description;


	@NotNull(message = "Owner Id is required")
	private Long ownerId;

	private User ownerName;

}
