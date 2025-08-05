package com.excelr.fooddeliveryapp.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.excelr.fooddeliveryapp.entity.Restaurant;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long>{
       List<Restaurant>findByOwnerId(Long ownerId);
  
       List<Restaurant> findByOwnerEmail(String email);
       


	boolean existsByName(String name);
}
