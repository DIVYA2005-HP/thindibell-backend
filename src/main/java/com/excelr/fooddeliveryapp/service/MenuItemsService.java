package com.excelr.fooddeliveryapp.service;

import java.util.List;

import com.excelr.fooddeliveryapp.dto.MenuItemsRequestDTO;
import com.excelr.fooddeliveryapp.dto.MenuItemsResponseDTO;

public interface MenuItemsService {

	MenuItemsResponseDTO createMenuItems(MenuItemsRequestDTO menuItemsRequestDTO);
	MenuItemsResponseDTO getMenuItemsById(Long id);
	List<MenuItemsResponseDTO> getMenuItemsByRestaurant(Long restaurantId);
	MenuItemsResponseDTO updateMenuItem(Long id, MenuItemsRequestDTO menuitemsDTO);
	void deleteMenuItem(Long id);
}
