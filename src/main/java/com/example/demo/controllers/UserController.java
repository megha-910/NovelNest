package com.example.demo.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.entities.User;
import com.example.demo.services.UserService;

@RestController
@RequestMapping("/user")
@CrossOrigin("http://localhost:5173")
public class UserController {

	    @Autowired
	    private UserService userService;

	    // Get user by ID
	    @GetMapping("/{id}")
	    public ResponseEntity<?> getUser(@PathVariable int id) {

	        User user = userService.getUser(id);

	        if (user == null) {
	            return ResponseEntity
	                    .status(HttpStatus.NOT_FOUND)
	                    .body("User not found");
	        }

	        return ResponseEntity
	                .status(HttpStatus.OK)
	                .body(user);
	    }


	    // Get all users - ADMIN
	    @GetMapping("/all")
	    @PreAuthorize("hasRole('ADMIN')")
	    public ResponseEntity<?> getAllUsers() {

	        List<User> users = userService.getAllUsers();

	        if (users.isEmpty()) {
	            return ResponseEntity
	                    .status(HttpStatus.NOT_FOUND)
	                    .body("No users found");
	        }

	        return ResponseEntity
	                .status(HttpStatus.OK)
	                .body(users);
	    }


	    // Delete user - ADMIN
	    @DeleteMapping("/{id}")
	    @PreAuthorize("hasRole('ADMIN')")
	    public ResponseEntity<String> deleteUser(
	            @PathVariable int id) {

	        boolean deleted = userService.deleteUser(id);

	        if (!deleted) {
	            return ResponseEntity
	                    .status(HttpStatus.NOT_FOUND)
	                    .body("User not found");
	        }

	        return ResponseEntity
	                .status(HttpStatus.OK)
	                .body("User deleted successfully");
	    }
	    
	    @PutMapping("/toggle-status/{userId}")
	    @PreAuthorize("hasRole('ADMIN')")
	    public ResponseEntity<?> toggleUserStatus(
	            @PathVariable Integer userId) {

	        try {

	            User user = userService.toggleUserStatus(userId);

	            String message = user.isActive()
	                    ? "User activated successfully"
	                    : "User deactivated successfully";

	            return ResponseEntity.ok(
	                    Map.of(
	                            "message", message,
	                            "user", user
	                    )
	            );

	        } catch (Exception e) {

	            e.printStackTrace();

	            return ResponseEntity
	                    .badRequest()
	                    .body(
	                            Map.of(
	                                    "message",
	                                    e.getMessage()
	                            )
	                    );
	        }
	    }
}

