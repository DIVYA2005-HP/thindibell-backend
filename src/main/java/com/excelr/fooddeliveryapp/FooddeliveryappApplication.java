package com.excelr.fooddeliveryapp;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

import lombok.extern.slf4j.Slf4j;

@Slf4j

@EnableCaching
@SpringBootApplication
public class FooddeliveryappApplication {

	private static final Logger LOGGER= LoggerFactory.getLogger(FooddeliveryappApplication.class);

	public static void main(String[] args) {
		SpringApplication.run(FooddeliveryappApplication.class, args);
		LOGGER.info("FOOD DELIVERY APPLICATION IS RUNNING NOW !!!");
	}


}
