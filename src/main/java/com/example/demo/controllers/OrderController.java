package com.example.demo.controllers;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.entities.Cart;
import com.example.demo.entities.CartItem;
import com.example.demo.entities.Novel;
import com.example.demo.entities.Order1;
import com.example.demo.entities.OrderItem;
import com.example.demo.entities.User;
import com.example.demo.helpers.ApiResponse;
import com.example.demo.repos.CartItemRepo;
import com.example.demo.repos.CartRepo;
import com.example.demo.repos.NovelRepo;
import com.example.demo.repos.OrderRepo;
import com.example.demo.repos.UserRepo;
import com.example.demo.services.OrderService;


@RestController
@RequestMapping("/order")
@CrossOrigin("http://localhost:5173")
public class OrderController {
	
	   @Autowired
	   OrderService oser;

	    @Autowired
	    private UserRepo userRepo;
	    
	    @Autowired
	    private CartRepo cartRepo;
	    
	    @Autowired
	    private CartItemRepo cartItemRepo;
	    
	    @Autowired
	    private NovelRepo novelRepo;
	    
	    @Autowired
	    private OrderRepo orderRepo;

	    @PostMapping("/create-order")
	    public ResponseEntity<?> createOrder(
	            Authentication authentication) {

	        try {
	            String username = authentication.getName();

	            Map<String, Object> response =
	                    oser.createRazorpayOrder(username);

	            return ResponseEntity.ok(response);

	        } catch (Exception e) {

	            e.printStackTrace();

	            return ResponseEntity
	                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
	                    .body(Map.of(
	                            "success", false,
	                            "message", e.getMessage()
	                    ));
	        }
	    }
	 
	    
	    
	    @PostMapping("/verify-payment")
	    public ResponseEntity<?> verifyPayment(
	            @RequestBody Map<String, String> request) {

	        try {

	            String razorpayOrderId =
	                    request.get(
	                            "razorpay_order_id");

	            String razorpayPaymentId =
	                    request.get(
	                            "razorpay_payment_id");

	            String razorpaySignature =
	                    request.get(
	                            "razorpay_signature");


	            boolean verified =
	                    oser.verifyPayment(
	                            razorpayOrderId,
	                            razorpayPaymentId,
	                            razorpaySignature);


	            if (!verified) {

	                return ResponseEntity
	                        .status(
	                                HttpStatus.BAD_REQUEST)
	                        .body(
	                                "Payment verification failed");
	            }


	            return ResponseEntity.ok(
	                    Map.of(
	                            "success",
	                            true,

	                            "message",
	                            "Payment verified successfully"
	                    )
	            );

	        } catch (Exception e) {

	            e.printStackTrace();

	            return ResponseEntity
	                    .status(
	                            HttpStatus.BAD_REQUEST)
	                    .body(
	                            e.getMessage());
	        }
	    }
	    
	    
	    @PostMapping("/save-order")
	    public ResponseEntity<?> saveOrder(
	            @RequestBody Map<String, Object> request,
	            Authentication authentication) {

	        try {

	            String username =
	                    authentication.getName();


	            double totalAmount =
	                    Double.parseDouble(
	                            request
	                                    .get("totalAmount")
	                                    .toString());

               String rid = (String) request.get("razorpayPaymentId");
            		                         
            		           
	          
	            Order1 order =
	                    oser.saveOrder(
	                            username,
	                            totalAmount,
	                            rid   //razorPayId
	                    		);


	            return ResponseEntity.ok(
	                    order);

	        } catch (Exception e) {

	            e.printStackTrace();

	            return ResponseEntity
	                    .status(
	                            HttpStatus.BAD_REQUEST)
	                    .body(
	                            e.getMessage());
	        }
	    }
	    
		@GetMapping("/my-orders")
		@PreAuthorize("hasRole('USER')")
		public ResponseEntity<?> getMyOrders(
		        Authentication authentication) {

		    try {

		        String username =
		            authentication.getName();

		        List<Order1> orders =
		            oser.getMyOrders(username);

		        return ResponseEntity.ok(orders);

		    } catch (RuntimeException e) {

		        return ResponseEntity
		                .status(HttpStatus.BAD_REQUEST)
		                .body(e.getMessage());
		    }
		}
		
		@PutMapping("/cancel/{orderId}")
		public ResponseEntity<?> cancelOrder(
		        @PathVariable Integer orderId,
		        Authentication authentication) {

		    try {
		        String username = authentication.getName();

		        Order1 order = oser.cancelOrder(orderId, username);

		        return ResponseEntity.ok(
		            Map.of(
		                "message", "Order cancelled successfully",
		                "order", order
		            )
		        );

		    } catch (RuntimeException e) {
		        return ResponseEntity
		                .badRequest()
		                .body(Map.of("message", e.getMessage()));
		    }
		}

	    
		@GetMapping("/allorders")
		@PreAuthorize("hasRole('ADMIN')")
		public ResponseEntity<?> allOrders(){
			
			List<Order1> li = oser.getAllOrders1();
			 return ResponseEntity.ok(
			            Map.of(
			                "message", "Order cancelled successfully",
			                "order", li
			            )
			        );
		}
		
		@PutMapping("/status/{orderId}")
		public ResponseEntity<?> updateOrderStatus(
		        @PathVariable Integer orderId,
		        @RequestBody Map<String, String> request) {

		    try {

		        String status = request.get("status");

		        if (status == null || status.isBlank()) {
		            return ResponseEntity
		                    .badRequest()
		                    .body(Map.of(
		                            "message",
		                            "Status is required"
		                    ));
		        }

		        Order1 order =
		                oser.updateOrderStatus(
		                        orderId,
		                        status.toUpperCase()
		                );

		        return ResponseEntity.ok(
		                Map.of(
		                        "message",
		                        "Order status updated successfully",
		                        "order",
		                        order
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