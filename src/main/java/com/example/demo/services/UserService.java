package com.example.demo.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.entities.User;
import com.example.demo.repos.UserRepo;

@Service
public class UserService {
	    @Autowired
	    private UserRepo userRepository;

	    // Get user by ID
	    public User getUser(int id) {
	        return userRepository.findById(id)
	                .orElse(null);
	    }
	    // Get all users
	    public List<User> getAllUsers() {
	        return userRepository.findAll();
	    }

	     // Delete user
	    public boolean deleteUser(int id) {
	        if (!userRepository.existsById(id)) {
	            return false;
	        }
	        userRepository.deleteById(id);
	        return true;
	    }
	
		public User toggleUserStatus(Integer userId) {

		    User user = userRepository.findById(userId)
		            .orElseThrow(() ->
		                    new RuntimeException("User not found")
		            );

		    user.setActive(!user.isActive());

		    return userRepository.save(user);
		}
}


