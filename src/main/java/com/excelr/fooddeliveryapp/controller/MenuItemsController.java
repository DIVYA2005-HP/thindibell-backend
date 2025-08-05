package com.excelr.fooddeliveryapp.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.excelr.fooddeliveryapp.dto.MenuItemsRequestDTO;
import com.excelr.fooddeliveryapp.dto.MenuItemsResponseDTO;
import com.excelr.fooddeliveryapp.service.MenuItemsService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/menu-items")
@Validated
@RequiredArgsConstructor
public class MenuItemsController {

	private final MenuItemsService menuItemsService;

	 @PostMapping
	 @PreAuthorize("hasAuthority('RESTAURANT_OWNER')") //Only Restaurant owners create Restaurants
	 public ResponseEntity<MenuItemsResponseDTO> createMenuItems(@Valid @RequestBody MenuItemsRequestDTO menuItemsRequestDTO){

		 MenuItemsResponseDTO createdMenuItem = menuItemsService.createMenuItems(menuItemsRequestDTO);
		return new ResponseEntity<>(createdMenuItem, HttpStatus.CREATED);

	 }


	 @GetMapping("/{id}")
	 @PreAuthorize("hasAnyAuthority('ADMIN','RESTAURANT_OWNER')")
	 public ResponseEntity<MenuItemsResponseDTO> getMenuItemsById(@PathVariable Long id){
		 MenuItemsResponseDTO itemResponse= menuItemsService.getMenuItemsById(id);
		return ResponseEntity.ok(itemResponse);

	 }

	 @GetMapping("/restaurant/{restaurantId}")
	 @PreAuthorize("hasAnyAuthority('ADMIN','RESTAURANT_OWNER')")
	 public ResponseEntity<List<MenuItemsResponseDTO>> getMenuItemsByRestaurant(@PathVariable Long restaurantId) {
		 List<MenuItemsResponseDTO> menuItem=menuItemsService.getMenuItemsByRestaurant(restaurantId);
		 return ResponseEntity.ok(menuItem);
	 }

	 @PutMapping("/{id}")
	 @PreAuthorize("hasAnyAuthority('ADMIN','RESTAURANT_OWNER')")
	 public ResponseEntity<MenuItemsResponseDTO> updateMenuItem(@PathVariable Long id, @Valid @RequestBody MenuItemsRequestDTO menuItemRequestDto){

		 MenuItemsResponseDTO updateMenuItem = menuItemsService.updateMenuItem(id, menuItemRequestDto);
		return ResponseEntity.ok(updateMenuItem);

	 }

	 @DeleteMapping("/{id}")
	 @PreAuthorize("hasAnyAuthority('ADMIN','RESTAURANT_OWNER')")
	 public ResponseEntity<Void> deleteMenuItem(@PathVariable Long id){
		 menuItemsService.deleteMenuItem(id);
		return ResponseEntity.noContent().build();

	 }

}
