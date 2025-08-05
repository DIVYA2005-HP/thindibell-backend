package com.excelr.fooddeliveryapp.serviceimpl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.excelr.fooddeliveryapp.dto.OrderItemRequestDTO;
import com.excelr.fooddeliveryapp.dto.OrderItemResponseDTO;
import com.excelr.fooddeliveryapp.dto.OrderRequestDTO;
import com.excelr.fooddeliveryapp.dto.OrderResponseDTO;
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
import com.excelr.fooddeliveryapp.repository.UserRepository;
import com.excelr.fooddeliveryapp.service.OrderService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
	private final OrdersRepository orderRepository;
	private final UserRepository userRepository;
	private final RestaurantRepository restaurantRepository;
	private final MenuItemRepoisitory menuItemRepository;
	private final OrderItemRepository orderItemRepository;
	private static final Logger log  = LoggerFactory.getLogger(OrderServiceImpl.class);
//  private final DeliveryPersonRepository deliveryPersonRepository;

	//Convert to DTO
		private OrderResponseDTO convertToDto(Order saveOrder) {
			List<OrderItemResponseDTO> itemResponseDto= saveOrder.getItems().stream()
					.map(item -> OrderItemResponseDTO.builder()
							.id(item.getId())
							.menuItemId(item.getMenuItem().getId())
							.menuItemName(item.getMenuItem().getName())
							.quantity(item.getQuantity())
							.price(item.getPriceAtOrder())
							.build())
					.collect(Collectors.toList());
			return OrderResponseDTO.builder()
					.id(saveOrder.getId())
					.customerId(saveOrder.getCustomer().getId())
					.userName(saveOrder.getCustomer().getUsername())
					.restaurantId(saveOrder.getRestaurant().getId())
					.restaurantName(saveOrder.getRestaurant().getName())
				//  .deliveryPersonId(order.getDeliveryPerson() != null ?
				// order.getDeliveryPerson().getId() : null)
				//  .deliveryPersonName(order.getDeliveryPerson() != null ?
				// order.getDeliveryPerson().getName() : null)
					.orderDate(saveOrder.getCreatedAt())
					.totalAmount(saveOrder.getTotalPrice())
					.orderStatus(saveOrder.getOrderStatus())
					.deliveryAddress(saveOrder.getDeliveryAddress())
					.items(itemResponseDto)
					.build();
		}


		@Override
		@Transactional
		public OrderResponseDTO createOrder(OrderRequestDTO orderRequestDto) {

		    User user = userRepository.findById(orderRequestDto.getCustomerId())
		            .orElseThrow(() -> new ResourceNotFoundException("Customer Not found with id " + orderRequestDto.getCustomerId()));

		    Restaurant restaurant = restaurantRepository.findById(orderRequestDto.getRestaurantId())
		            .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id " + orderRequestDto.getRestaurantId()));

		    double totalPrice = 0.0;
		    List<OrderItem> orderItems = new ArrayList<>();

		    // Prepare order items and calculate total price
		    for (OrderItemRequestDTO itemDTO : orderRequestDto.getItems()) {
		        MenuItem menuItem = menuItemRepository.findById(itemDTO.getMenuItemId())
		                .orElseThrow(() -> new ResourceNotFoundException("Menu Item Not Found With Id " + itemDTO.getMenuItemId()));

		        double itemPrice = menuItem.getPrice() * itemDTO.getQuantity();
		        totalPrice += itemPrice;

		        OrderItem orderItem = OrderItem.builder()
		                .menuItem(menuItem)
		                .quantity(itemDTO.getQuantity())
		                .priceAtOrder(itemPrice)
		                .build();
		        orderItems.add(orderItem);
		    }

		    // ✅ Create the order
		    Order order = Order.builder()
		            .customer(user)
		            .restaurant(restaurant)
		            .orderTime(LocalDateTime.now())
		            .createdAt(LocalDateTime.now())
		            .orderStatus(OrderStatus.PENDING)
		            .paymentStatus(PaymentStatus.PENDING) // ✅ This must be set correctly
		            .deliveryAddress(orderRequestDto.getDeliveryAddress())
		            .totalPrice(totalPrice)
		            .build();

		    // ✅ Log the payment status before saving
		    log.info("Saving Order with PaymentStatus = {}", order.getPaymentStatus());

		    // Save the order
		    Order savedOrder = orderRepository.save(order);

		    // Set order reference in order items
		    for (OrderItem item : orderItems) {
		        item.setOrder(savedOrder);
		    }

		    orderItemRepository.saveAll(orderItems);

		    // Set items in order and save again
		    savedOrder.setItems(orderItems);
		    Order finalOrder = orderRepository.save(savedOrder);

		    return convertToDto(finalOrder);
		}


	@Override
	public OrderResponseDTO getOrderById(Long id) {
		Order order = orderRepository.findById(id)
				.orElseThrow(()-> new ResourceNotFoundException("Order Not Found with id " + id));
		return convertToDto(order);
	}

	@Override
	public List<OrderResponseDTO> getAllOrders() {
		return orderRepository.findAll().stream()
				.map(this::convertToDto)
				.collect(Collectors.toList());
	}

	@Override
	public List<OrderResponseDTO> getOrdersByCustomerId(Long customerId) {
		if(!userRepository.existsById(customerId)) {
			throw new ResourceNotFoundException("User not found with Id :" + customerId);
		}
		return orderRepository.findBycustomerId(customerId).stream()
				.map(this::convertToDto)
				.collect(Collectors.toList());
	}

	@Override
	public List<OrderResponseDTO> getOrderByRestaurantId(Long restaurantId) {
	if(!restaurantRepository.existsById(restaurantId)) {
		throw new ResourceNotFoundException("Restaurant not found with Id : " + restaurantId);
	}
		return orderRepository.findByRestaurantId(restaurantId).stream()
				.map(this::convertToDto)
				.collect(Collectors.toList());
	}

	@Override
	@Transactional
	public OrderResponseDTO updateOrderStatus(Long id, OrderStatus newStatus) {
	Order exisOrders= orderRepository.findById(id)
			.orElseThrow(()-> new ResourceNotFoundException("Order not found with id" + id));
	
	// Business Logic for status transitions (example):
	// Only allow certain transitions . For instance , PENDING-CONFIRMED, CONFIRMED-PREPARING etc.
	//Prevent cancelled orders from changing state (unless for admin override).
	
	if(exisOrders.getOrderStatus()==OrderStatus.DELIVERED ||
			exisOrders.getOrderStatus()==OrderStatus.CANCELLED) {
		throw new IllegalStateException("Cannot change status of a delivered or cancelled order.");
	}
	
	//Further checks can be added ex: an order can only be 'OUT_FOR_DELIVERY' if a delivery person assigned.
	
	if(newStatus==OrderStatus.OUT_FOR_DELIVERY && exisOrders.getDeliveryPerson()==null) {
		throw new IllegalStateException("Order must have a delivery person assigned before being out for delivery.");
	}
	
	 exisOrders.setOrderStatus(newStatus);
	 Order updatedOrder= orderRepository.save(exisOrders);
	
		return convertToDto(updatedOrder);
	}

	@Override
	@Transactional
	public OrderResponseDTO updateOrder(Long id, OrderRequestDTO orderRequestDto) {
	Order exiOrders=orderRepository.findById(id)
			.orElseThrow(()-> new ResourceNotFoundException("Order not found with id" + id));

	//update order details
	exiOrders.setDeliveryAddress(orderRequestDto.getDeliveryAddress());
	exiOrders.getItems().clear();

	orderItemRepository.deleteAll(orderItemRepository.findByOrderId(exiOrders.getId()));

	Double newTotalAmount=0.0;
	for(OrderItemRequestDTO itemRequestDto : orderRequestDto.getItems()) {
		MenuItem menuItem = menuItemRepository.findById(itemRequestDto.getMenuItemId())
				.orElseThrow(()-> new ResourceNotFoundException("Menu item not found with Id " +itemRequestDto.getMenuItemId()));

		Double itemPrice = menuItem.getPrice() * itemRequestDto.getQuantity();
		newTotalAmount += itemPrice;

		OrderItem newOrderItem = OrderItem.builder()
				.menuItem(menuItem)
				.quantity(itemRequestDto.getQuantity())
				.priceAtOrder(itemPrice)
				.order(exiOrders)
				.build();

		exiOrders.addOrderItem(newOrderItem);
	}

	exiOrders.setTotalPrice(newTotalAmount);
	Order updateOrder = orderRepository.save(exiOrders);

		return convertToDto(updateOrder);
	}

	@Override
	@Transactional
	public void deleteOrder(Long id) {
		Order order = orderRepository.findById(id)
				.orElseThrow(()-> new ResourceNotFoundException("Order not found with id " + id));

		orderRepository.delete(order);

	}

//	@Override
//	@Transactional
//	public OrderResponseDTO assignDeliveryPerson(Long orderId, Long deliveryPersonId) {
//		Order order = orderRepository.findById(orderId)
//				.orElseThrow(()-> new ResourceNotFoundException("Order not found with order id " + orderId));
//		
//		DeliveryPerson deliveryPerson = deliveryPersonRepository.findById(deliveryPersonId)
	// .orElseThrow(()-> new ResourceNotFoundException("Delivery person not found with id :") + deliveryPersonId);
	
	// Business Rule : Only assign if order is in a suitable status(ex: CONFIRMED, PREPARING)
	
	//if(order.getOrderStarus() != OrderStatus.CONFIRMED && order.getOrderStatus() != OrderStatus.PREPARING){
	// throw new IlleagalStateException("cannot assign delivery person to an order that is not CONFIRMED or PREPARING. Current status:" 
	//              +order.getOrderStatus());
	//    }
	
	//   order.setDeliveryPerson(deliveryPerson);
	//   order.setOrderStatus(OrderStatus.OUT_FOR_DELIVERY);
	
	//   Order updateOrder = orderRepository.save(order);
//		return convertToDto(updateOrder);
//	}


}
