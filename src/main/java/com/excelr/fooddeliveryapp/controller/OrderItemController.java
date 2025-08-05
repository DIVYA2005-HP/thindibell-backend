package com.excelr.fooddeliveryapp.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.excelr.fooddeliveryapp.dto.OrderItemRequestDTO;
import com.excelr.fooddeliveryapp.dto.OrderItemResponseDTO;
import com.excelr.fooddeliveryapp.service.OrderItemService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/order-items")
@RequiredArgsConstructor
public class OrderItemController {
 
	private final OrderItemService orderItemService;

	@GetMapping("/{orderItemId}")
	@PreAuthorize("hasAnyRole('ADMIN', 'RESTAURANT_OWNER')")
	public ResponseEntity<OrderItemResponseDTO> getOrderItemById(@PathVariable Long orderItemId){
		OrderItemResponseDTO orderItem = orderItemService.getOrderItemById(orderItemId);
		return ResponseEntity.ok(orderItem);
	}
	
	@GetMapping
	@PreAuthorize("hasAnyRole('ADMIN', 'RESTAURANT_OWNER')")
	public ResponseEntity<List<OrderItemResponseDTO>> getAllOrderItems(){
		
		List<OrderItemResponseDTO> orderItems = orderItemService.getAllOrderItems();
		return ResponseEntity.ok(orderItems);
		
	}
	
	@GetMapping("/order/{orderId}")
	@PreAuthorize("hasAnyRole('ADMIN', 'RESTAURANT_OWNER','CUSTOMER')")
	public ResponseEntity<List<OrderItemResponseDTO>> getOrderItemByorderId(@PathVariable Long orderId){
		List<OrderItemResponseDTO> orderItem = orderItemService.getOrderItemsByOrderId(orderId);
		return ResponseEntity.ok(orderItem);	
	}
	
	@PutMapping("/{id}")
	@PreAuthorize("hasAnyRole('ADMIN', 'RESTAURANT_OWNER')")
	public ResponseEntity<OrderItemResponseDTO> updateOrderItem(@PathVariable Long id , @Valid @RequestBody OrderItemRequestDTO orderItemRequestDto){
		OrderItemResponseDTO updatedOrderItem = orderItemService.updateOrderItem(id, orderItemRequestDto);
		return ResponseEntity.ok(updatedOrderItem);
		
	}
	 @DeleteMapping("/{id}")
	    public ResponseEntity<String> deleteOrderItem(@PathVariable Long id) {
	        orderItemService.deleteOrderItem(id);
	        return ResponseEntity.ok("Order item deleted successfully");
	    }
}
