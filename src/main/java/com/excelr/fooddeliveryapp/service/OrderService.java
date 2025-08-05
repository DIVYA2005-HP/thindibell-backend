package com.excelr.fooddeliveryapp.service;

import java.util.List;

import com.excelr.fooddeliveryapp.dto.OrderRequestDTO;
import com.excelr.fooddeliveryapp.dto.OrderResponseDTO;
import com.excelr.fooddeliveryapp.enums.OrderStatus;

public interface OrderService {

	OrderResponseDTO createOrder(OrderRequestDTO orderRequestDto);
	OrderResponseDTO getOrderById(Long id);
	List<OrderResponseDTO> getAllOrders();
	List<OrderResponseDTO> getOrdersByCustomerId(Long customerId);
	List<OrderResponseDTO> getOrderByRestaurantId(Long restaurantId);

	OrderResponseDTO updateOrderStatus(Long id, OrderStatus newStatus);

	OrderResponseDTO updateOrder(Long id, OrderRequestDTO orderRequestDto);
	
	//OrderResponseDTO assignDeliveryPerson(Long orderId, Long deliveryPersonId);

	void deleteOrder(Long id);

}
