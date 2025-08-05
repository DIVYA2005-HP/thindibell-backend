package com.excelr.fooddeliveryapp.serviceimpl;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.excelr.fooddeliveryapp.dto.OrderItemRequestDTO;
import com.excelr.fooddeliveryapp.dto.OrderItemResponseDTO;
import com.excelr.fooddeliveryapp.entity.MenuItem;
import com.excelr.fooddeliveryapp.entity.Order;
import com.excelr.fooddeliveryapp.entity.OrderItem;
import com.excelr.fooddeliveryapp.entity.Restaurant;
import com.excelr.fooddeliveryapp.entity.User;
import com.excelr.fooddeliveryapp.enums.OrderStatus;
import com.excelr.fooddeliveryapp.enums.PaymentStatus;
import com.excelr.fooddeliveryapp.exception.ResourceNotFoundException;
import com.excelr.fooddeliveryapp.repository.MenuItemRepoisitory;
import com.excelr.fooddeliveryapp.repository.OrderItemRepository;
import com.excelr.fooddeliveryapp.repository.OrdersRepository;
import com.excelr.fooddeliveryapp.repository.RestaurantRepository;
import com.excelr.fooddeliveryapp.service.OrderItemService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderItemServiceImpl implements OrderItemService {

	private final OrderItemRepository orderItemRepository;
	private final OrdersRepository orderRepository;
	private final MenuItemRepoisitory menuItemRepository;
	private final RestaurantRepository restaurantRepository;
	private User customer;

	private OrderItemResponseDTO convertToDto(OrderItem orderItem) {
		return OrderItemResponseDTO.builder()
				.id(orderItem.getId())
				.quantity(orderItem.getQuantity())
				.price(orderItem.getPriceAtOrder())
				.orderId(orderItem.getOrder() !=null ? orderItem.getOrder().getId() : null)
				.menuItemId(orderItem.getMenuItem().getId())
				.menuItemName(orderItem.getMenuItem().getName())
				.build();
	}
//
//	private OrderItems convertToEntity(OrderItemRequestDTO dto , Orders order, MenuItems menuItem) {
//
//		return OrderItems.builder()
//				.quantity(dto.getQuantity())
//				.priceAtOrder(menuItem.getPrice()* dto.getQuantity())
//				.order(order)
//				.menuItem(menuItem)
//				.build();
//
//	}

//	@Override
//	@Transactional
//	public OrderItemResponseDTO createOrderItem(OrderItemRequestDTO orderItemRequestDto) {
//		Order order= orderRepository.findById(orderItemRequestDto.getOrderId())
//				.orElseThrow(()-> new ResourceNotFoundException("Order not found with id :" +orderItemRequestDto.getOrderId()));
//
//		MenuItems menuItem = menuItemRepository.findById(orderItemRequestDto.getMenuItemId())
//				.orElseThrow(()-> new ResourceNotFoundException("MenuItem not found with id" + orderItemRequestDto.getMenuItemId()));
//
//		Double calculatedPrice = menuItem.getPrice() * orderItemRequestDto.getQuantity();
//
//		OrderItems orderItem = OrderItems.builder()
//				.quantity(orderItemRequestDto.getQuantity())
//				.priceAtOrder(calculatedPrice)
//				.order(order)
//				.menuItem(menuItem)
//				.build();
//
//		OrderItems savedOrderItem = orderItemRepository.save(orderItem);
//
//		return convertToDto(savedOrderItem);
//	}


	@Override
	public OrderItemResponseDTO getOrderItemById(Long orderItemId) {
		OrderItem orderItem = orderItemRepository.findById(orderItemId)
				.orElseThrow(()-> new ResourceNotFoundException("Order item not found with id : " + orderItemId ));
		return convertToDto(orderItem);

	}

	@Override
	public List<OrderItemResponseDTO> getAllOrderItems() {
	    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
	    String username = authentication.getName();
	    Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();

	    // Debug print
	    System.out.println("User: " + username);
	    authorities.forEach(a -> System.out.println("Authority: " + a.getAuthority()));

	    // ADMIN access
	    if (hasAuthority(authorities, "ADMIN", "ROLE_ADMIN")) {
	        return orderItemRepository.findAll().stream()
	                .map(this::convertToDto)
	                .collect(Collectors.toList());
	    }

	    // RESTAURANT_OWNER access
	    if (hasAuthority(authorities, "RESTAURANT_OWNER", "ROLE_RESTAURANT_OWNER", "RESTAURANT")) {
	        List<Restaurant> restaurants = restaurantRepository.findByOwnerEmail(username);
	        Restaurant restaurant = restaurants.stream()
	            .findFirst()
	            .orElseThrow(() -> new UsernameNotFoundException("No restaurant found for owner: " + username));

	        Long restaurantId = restaurant.getId();

	        return orderItemRepository.findByOrder_Restaurant_Id(restaurantId).stream()
	            .map(this::convertToDto)
	            .collect(Collectors.toList());
	    

	    }

	    throw new AccessDeniedException("You are not authorized to view order items.");
	}

	private boolean hasAuthority(Collection<? extends GrantedAuthority> authorities, String... roles) {
	    for (String role : roles) {
	        if (authorities.stream().anyMatch(a -> a.getAuthority().equalsIgnoreCase(role))) {
	            return true;
	        }
	    }
	    return false;
	}


	
	
	@Override
	public List<OrderItemResponseDTO> getOrderItemsByOrderId(Long orderId) {
		if(!orderRepository.existsById(orderId)) {
			throw new ResourceNotFoundException("Order not found with Id " + orderId);
		}
		return orderItemRepository.findByOrderId(orderId).stream()
				.map(this::convertToDto)
				.collect(Collectors.toList());
		
	}
	
	@Override
	@Transactional
	public OrderItemResponseDTO updateOrderItem(Long id, OrderItemRequestDTO orderItemRequestDto) {
	    OrderItem existingOrderItem = orderItemRepository.findById(id)
	            .orElseThrow(() -> new ResourceNotFoundException("Order Item Not Found with Id: " + id));

	    Order parentOrder = existingOrderItem.getOrder();
	    if (parentOrder == null) {
	        throw new IllegalStateException("Order item is not associated with an order");
	    }

	    if (parentOrder.getOrderStatus() == OrderStatus.DELIVERED ||
	        parentOrder.getOrderStatus() == OrderStatus.CANCELLED) {
	        throw new IllegalStateException("Cannot update order item for an order that is already " + parentOrder.getOrderStatus());
	    }

	    MenuItem menuItem = menuItemRepository.findById(orderItemRequestDto.getMenuItemId())
	            .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with id " + orderItemRequestDto.getMenuItemId()));

	    Double calculatedPrice = menuItem.getPrice() * orderItemRequestDto.getQuantity();

	    existingOrderItem.setQuantity(orderItemRequestDto.getQuantity());
	    existingOrderItem.setPriceAtOrder(calculatedPrice);
	    existingOrderItem.setMenuItem(menuItem);

	    OrderItem updatedOrderItem = orderItemRepository.save(existingOrderItem);

	    // ✅ Recalculate the total price of the parent order
	    double newTotal = parentOrder.getItems().stream()
	            .mapToDouble(OrderItem::getPriceAtOrder)
	            .sum();

	    parentOrder.setTotalPrice(newTotal);
	    orderRepository.save(parentOrder);

	    return convertToDto(updatedOrderItem);
	}

	
	@Override
	@Transactional
	public void deleteOrderItem(Long id) {
	    // Fetch the order item or throw error
	    OrderItem orderItem = orderItemRepository.findById(id)
	            .orElseThrow(() -> new ResourceNotFoundException("Order Item not found with Id: " + id));

	    // Get parent order
	    Order parentOrder = orderItem.getOrder();
	    if (parentOrder == null) {
	        throw new IllegalStateException("Order Item is not associated with any order.");
	    }

	    // Prevent deletion if order is already in a final state
	    if (parentOrder.getOrderStatus() == OrderStatus.DELIVERED ||
	        parentOrder.getOrderStatus() == OrderStatus.CANCELLED) {
	        throw new IllegalStateException("Cannot delete order item for an order that is already " + parentOrder.getOrderStatus());
	    }

	    // Delete the order item
	    orderItemRepository.delete(orderItem);

	    // Remove from order's item list (in memory)
	    parentOrder.getItems().removeIf(item -> item.getId().equals(orderItem.getId()));

	    // Recalculate total price based on remaining items
	    double newTotal = parentOrder.getItems().stream()
	            .mapToDouble(OrderItem::getPriceAtOrder)
	            .sum();

	    parentOrder.setTotalPrice(newTotal);
	    orderRepository.save(parentOrder);
	}



}
