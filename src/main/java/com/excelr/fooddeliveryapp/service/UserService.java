package com.excelr.fooddeliveryapp.service;

import java.util.List;

import com.excelr.fooddeliveryapp.dto.UserDTO;

				public interface UserService {
				UserDTO getUserById(Long Id);

				List<UserDTO >getAllUsers();

				UserDTO updateUser(Long Id, UserDTO userDTO);

				void deleteUser(Long Id);

				UserDTO getCurrentUser(); // get details of the authenticated user

}
