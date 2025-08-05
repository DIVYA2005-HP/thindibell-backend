package com.excelr.fooddeliveryapp.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.excelr.fooddeliveryapp.dto.OrderRequestDTO;
import com.excelr.fooddeliveryapp.dto.OrderResponseDTO;
import com.excelr.fooddeliveryapp.enums.OrderStatus;
import com.excelr.fooddeliveryapp.repository.OrdersRepository;
import com.excelr.fooddeliveryapp.service.OrderService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/orders")
public class OrderController {

	private final OrderService orderService;
    private final OrdersRepository orderRepository;
	//Create a new Order
	@PostMapping
	@PreAuthorize("hasRole('CUSTOMER')")
	public ResponseEntity<OrderResponseDTO> createOrder(@Valid @RequestBody OrderRequestDTO orderRequestDto){
		OrderResponseDTO createOrder= orderService.createOrder(orderRequestDto);
		return new ResponseEntity<>(createOrder , HttpStatus.CREATED);

	}
	
	@GetMapping("/{orderId}")
	@PreAuthorize("hasRole('ADMIN') or hasRole('RESTAURANT_OWNER') or hasRole('ADMIN')")
	public ResponseEntity<OrderResponseDTO> getOrderById(@PathVariable Long orderId){
		OrderResponseDTO order = orderService.getOrderById(orderId);
		return ResponseEntity.ok(order);
		
	}
	
	@GetMapping("/user/{customerId}")
	@PreAuthorize("hasRole('CUSTOMER')")
	public ResponseEntity<List<OrderResponseDTO>> getAllOrders(@PathVariable Long customerId){
		List<OrderResponseDTO> orders= orderService.getAllOrders();
		return ResponseEntity.ok(orders);
		
	}
	
	@GetMapping("/restaurant/{restaurantId}")
	@PreAuthorize("hasRole('CUSTOMER')")
	public ResponseEntity<List<OrderResponseDTO>> getOrdersByRestaurantId(@PathVariable Long restaurantId) {
		
		List<OrderResponseDTO> orders = orderService.getOrderByRestaurantId(restaurantId);
		return ResponseEntity.ok(orders);
	}
	
	@PatchMapping("/{orderId}")
	@PreAuthorize("hasRole('ADMIN') or hasRole('RESTAURANT_OWNER') or hasRole('DELIVERY_PERSON)")
	public ResponseEntity<OrderResponseDTO> updateOrderStatus(@PathVariable Long orderId, @Valid @RequestParam OrderStatus orderStatus){
		
		OrderResponseDTO updateOrder= orderService.updateOrderStatus(orderId, orderStatus);
		return ResponseEntity.ok(updateOrder);
	}
	
	@PutMapping("/{orderId}")
	@PreAuthorize("hasRole('ADMIN') or hasRole('CUSTOMER')")
	// CUSTOMER(OWN Order)
	public ResponseEntity<OrderResponseDTO> updateOrder(@PathVariable Long orderId, @Valid @RequestBody OrderRequestDTO orderRequestDTO){
		OrderResponseDTO updatedOrder= orderService.updateOrder(orderId, orderRequestDTO);
		return ResponseEntity.ok(updatedOrder);
		
	}
	
	@DeleteMapping("/{orderId}")
	@PreAuthorize("hasRole('ADMIN') or hasRole('CUSTOMER')")
	//CUSTOMER (Own Order before dispatched)
	
	public ResponseEntity<Void> deleteOrder(@PathVariable Long orderId){
		orderService.deleteOrder(orderId);
		return ResponseEntity.noContent().build();
		
	}
	


}
