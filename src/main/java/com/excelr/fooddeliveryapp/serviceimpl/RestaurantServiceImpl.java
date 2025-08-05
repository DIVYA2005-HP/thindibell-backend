package com.excelr.fooddeliveryapp.serviceimpl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.excelr.fooddeliveryapp.dto.RestaurantRequestDTO;
import com.excelr.fooddeliveryapp.dto.RestaurantResponseDTO;
import com.excelr.fooddeliveryapp.entity.Restaurant;
import com.excelr.fooddeliveryapp.entity.User;
import com.excelr.fooddeliveryapp.enums.Role;
import com.excelr.fooddeliveryapp.exception.ResourceNotFoundException;
import com.excelr.fooddeliveryapp.repository.RestaurantRepository;
import com.excelr.fooddeliveryapp.repository.UserRepository;
import com.excelr.fooddeliveryapp.service.RestaurantService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RestaurantServiceImpl implements RestaurantService{

	private final RestaurantRepository restaurantRepository;
	private final UserRepository userRepository;

	private RestaurantResponseDTO convertToDto(Restaurant restaurant) {
	    Long ownerId = null;
	    String ownerName = null;

	    if (restaurant.getOwner() != null) {
	        ownerId = restaurant.getOwner().getId();

	        User owner=userRepository.findById(ownerId)
	        		.orElse(null);

	        if(owner != null) {
	        	ownerName = owner.getName();
	        }
	    }

	    return RestaurantResponseDTO.builder()
	            .id(restaurant.getId())
	            .name(restaurant.getName())
	            .location(restaurant.getLocation())
	            .description(restaurant.getDescription())
	            .ownerId(ownerId)
	            .ownerName(ownerName)
	            .build();
	}

    // Helper method to convert Request DTO to Entity (for creation/update)
	private Restaurant convertToEntity(RestaurantRequestDTO dto, Restaurant restaurant) {
	    if (restaurant == null) {
	        restaurant = new Restaurant();
	    }

	    restaurant.setName(dto.getName());
	    restaurant.setLocation(dto.getLocation());
	    restaurant.setDescription(dto.getDescription());
	   // restaurant.setOwnerName(dto.getOwnerName());

	    // ✅ Fetch and assign owner
	    User owner = userRepository.findById(dto.getOwnerId())
	            .orElseThrow(() -> new ResourceNotFoundException("User (owner) not found with ID: " + dto.getOwnerId()));

	    // Optional: role check
	    if (owner.getRole() != null && !owner.getRole().equals(Role.RESTAURANT_OWNER)) {
	        throw new IllegalArgumentException("User with ID " + dto.getOwnerId() + " is not a RESTAURANT_OWNER.");
	    }

	    restaurant.setOwner(owner); // ✅ correctly set owner (User entity)

	    return restaurant;
	}

     // Create Restaurant
    @Override
    public RestaurantResponseDTO createRestaurant(RestaurantRequestDTO restaurantRequestDTO) {
        // Check if with ownerId already has a restaurant
        List<Restaurant> existing = restaurantRepository.findByOwnerId(restaurantRequestDTO.getOwnerId());
        if (!existing.isEmpty()) {
            throw new IllegalArgumentException("Owner with ID " + restaurantRequestDTO.getOwnerId() + " already has a restaurant.");
        }

        //  Check if restaurant name exists
//        if (restaurantRepository.existsByName(restaurantRequestDTO.getName())) {
//            throw new IllegalArgumentException("Restaurant with name " + restaurantRequestDTO.getName() + " already exists.");
//        }

        Restaurant restaurant = convertToEntity(restaurantRequestDTO, null);
        Restaurant savedRestaurant = restaurantRepository.save(restaurant);
        return convertToDto(savedRestaurant);
    }

     // Find By Id
	@Override
	public RestaurantResponseDTO getRestaurantById(Long Id) {
		Restaurant restaurants= restaurantRepository.findById(Id)
				.orElseThrow(()-> new ResourceNotFoundException("Restaurant not found with Id " + Id));
		return convertToDto(restaurants);
	}

	@Override
	public List<RestaurantResponseDTO> getAllRestaurans() {

		return restaurantRepository.findAll().stream()
				.map(this::convertToDto)
				.collect(Collectors.toList());
	}

	@Override
	public List<RestaurantResponseDTO> getRestaurantByOwner(Long ownerId) {
		if(!userRepository.existsById(ownerId)) {
			throw new ResourceNotFoundException("User (owner) not found with id :" + ownerId);
		}
		return restaurantRepository.findByOwnerId(ownerId).stream()
				.map(this::convertToDto)
				.collect(Collectors.toList());
	}

	@Override
	public RestaurantResponseDTO updateRestaurant(Long id, RestaurantRequestDTO restaurantRequestDTO) {
		Restaurant existingRestaurant = restaurantRepository.findById(id)
				.orElseThrow(()->new ResourceNotFoundException("Restaurant Not Found with id " + id));

		if (!existingRestaurant.getName().equals(restaurantRequestDTO.getName()) &&
	            restaurantRepository.existsByName(restaurantRequestDTO.getName())) {
	            throw new IllegalArgumentException("Restaurant with name '" + restaurantRequestDTO.getName() + "' already exists.");
	        }

	        Restaurant updatedRestaurant = convertToEntity(restaurantRequestDTO, existingRestaurant);
	        Restaurant savedRestaurant = restaurantRepository.save(updatedRestaurant);
	        return convertToDto(savedRestaurant);
	    }

	@Override
	public void deleteRestaurant(Long id) {
		if(!restaurantRepository.existsById(id)) {
			throw new ResourceNotFoundException("Restaurant not found with id" + id);
		}
		restaurantRepository.deleteById(id);
	}




}
