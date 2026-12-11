package com.example.demo.services;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.entities.Cart;
import com.example.demo.entities.CartItem;
import com.example.demo.entities.Novel;
import com.example.demo.entities.Order1;
import com.example.demo.entities.User;
import com.example.demo.repos.CartItemRepo;
import com.example.demo.repos.CartRepo;
import com.example.demo.repos.NovelRepo;
import com.example.demo.repos.OrderRepo;
import com.example.demo.repos.UserRepo;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;

@Service
public class OrderService {
	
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

	
	public List<Order1> getMyOrders(String username) {

	    User user = userRepo.findByUsername(username)
	            .orElseThrow(() ->
	                new RuntimeException("User not found"));

	    return orderRepo.findByUserId(user.getId());
	}


//	create order
	
	 private final String razorpayKey = 
			 "rzp_test_TfV3Rv9G4sGK0U";
	 private final String razorpaySecret = 
			 "gcLd9s8EfPAnU3y3nOAEiuDi";
	
	   public Map<String, Object> createRazorpayOrder(String username) throws RazorpayException {
		// TODO Auto-generated method stub
		   
		   // 1. Find logged-in user
	        User user = userRepo.findByUsername(username)
	                .orElseThrow(() ->
	                        new RuntimeException("User not found"));


	        // 2. Find user's CART
	        Cart cart = cartRepo.findByUserId(user.getId())
	                .orElseThrow(() ->
	                        new RuntimeException("Cart not found"));


	        // 3. Check cart items
	        if (cart.getItems() == null ||
	            cart.getItems().isEmpty()) {

	            throw new RuntimeException("Cart is empty");
	        }


	        // 4. Calculate total
	        double totalAmount = 0;

	        for (CartItem item : cart.getItems()) {

	            Novel novel = item.getNovel();

	            // Check novel
	            if (novel == null) {

	                throw new RuntimeException(
	                        "Novel not found in cart"
	                );
	            }


	            // Check quantity
	            if (item.getQuantity() <= 0) {

	                throw new RuntimeException(
	                        "Invalid quantity"
	                );
	            }


	            // Check stock
	            if (novel.getStock() < item.getQuantity()) {

	                throw new RuntimeException(
	                        novel.getTitle()
	                        + " does not have enough stock"
	                );
	            }


	            // Calculate item price
	            totalAmount +=
	                    novel.getPrice()
	                    * item.getQuantity();
	        }


	        // 5. Convert rupees to paise
	        int amount =
	                (int) Math.round(totalAmount * 100);


	        // 6. Create Razorpay client
	        RazorpayClient razorpayClient =
	                new RazorpayClient(
	                        razorpayKey,
	                        razorpaySecret
	                );


	        // 7. Create Razorpay request
	        JSONObject orderRequest =
	                new JSONObject();

	        orderRequest.put(
	                "amount",
	                amount
	        );

	        orderRequest.put(
	                "currency",
	                "INR"
	        );

	        orderRequest.put(
	                "receipt",
	                "novelnest_"
	                + System.currentTimeMillis()
	        );

	        orderRequest.put(
	                "payment_capture",
	                1
	        );


	        // 8. Create Razorpay order
	        com.razorpay.Order razorpayOrder =
	                razorpayClient.orders.create(
	                        orderRequest
	                );


	        // 9. Send response to React
	        Map<String, Object> response =
	                new HashMap<>();

	        response.put(
	                "id",
	                razorpayOrder.get("id")
	        );

	        response.put(
	                "amount",
	                razorpayOrder.get("amount")
	        );

	        response.put(
	                "currency",
	                razorpayOrder.get("currency")
	        );

	        // Only Key ID goes to frontend
	        response.put(
	                "key",
	                razorpayKey
	        );


	        return response;
	}



	public List<Order1> getOrdersByUser(Integer userId) {
		// TODO Auto-generated method stub
		return orderRepo.findOrderByUserId(userId);
	}

		public boolean verifyPayment(
		        String razorpayOrderId,
		        String razorpayPaymentId,
		        String razorpaySignature) {

		    try {

		        String payload =
		                razorpayOrderId
		                + "|"
		                + razorpayPaymentId;

		        String generatedSignature =
		                hmacSha256(
		                        payload,
		                        razorpaySecret);

		        return generatedSignature.equals(
		                razorpaySignature);

		    } catch (Exception e) {

		        e.printStackTrace();

		        return false;
		    }
		}
	

	private String hmacSha256(
	        String data,
	        String secret) throws Exception {

	    javax.crypto.Mac mac =
	            javax.crypto.Mac.getInstance(
	                    "HmacSHA256");

	    javax.crypto.spec.SecretKeySpec secretKey =
	            new javax.crypto.spec.SecretKeySpec(
	                    secret.getBytes(
	                            java.nio.charset.StandardCharsets.UTF_8),
	                    "HmacSHA256");

	    mac.init(secretKey);

	    byte[] hash =
	            mac.doFinal(
	                    data.getBytes(
	                            java.nio.charset.StandardCharsets.UTF_8));

	    StringBuilder hexString =
	            new StringBuilder();

	    for (byte b : hash) {

	        String hex =
	                Integer.toHexString(
	                        0xff & b);

	        if (hex.length() == 1) {
	            hexString.append('0');
	        }

	        hexString.append(hex);
	    }

	    return hexString.toString();
	}

	public Order1 saveOrder(
	        String username,
	        double totalAmount,
	        String rid
			) {

	    User user = userRepo
	            .findByUsername(username)
	            .orElseThrow(() ->
	                    new RuntimeException(
	                            "User not found"));

	    Order1 order = new Order1();

	    order.setUser(user);

	    order.setTotalAmount(
	            totalAmount);

	    order.setStatus(
	            "PAID");
	    order.setRazorpayPaymentId(rid);

	    return orderRepo.save(order);
	}


       
		public Order1 cancelOrder(Integer orderId, String username) {

		    User user = userRepo.findByUsername(username)
		            .orElseThrow(() ->
		                    new RuntimeException("User not found"));

		    Order1 order = orderRepo.findById(orderId)
		            .orElseThrow(() ->
		                    new RuntimeException("Order not found"));

		    // Check that this order belongs to logged-in user
		    if (!order.getUser().getId().equals(user.getId())) {
		        throw new RuntimeException("You cannot cancel this order");
		    }

		    // Check order status
		    if ("CANCELLED".equals(order.getStatus())) {
		        throw new RuntimeException("Order is already cancelled");
		    }

		    if ("DELIVERED".equals(order.getStatus())) {
		        throw new RuntimeException(
		                "Delivered order cannot be cancelled");
		    }

		    // Get Razorpay Payment ID
		    String paymentId = order.getRazorpayPaymentId();

		    if (paymentId == null || paymentId.isBlank()) {
		        throw new RuntimeException(
		                "Razorpay Payment ID not found");
		    }

		    try {

		        // Create Razorpay client
		        RazorpayClient razorpayClient =
		                new RazorpayClient(
		                        razorpayKey,
		                        razorpaySecret
		                );

		        // Create refund request
		        JSONObject refundRequest = new JSONObject();

		        int refundAmount =
		                (int) Math.round(
		                        order.getTotalAmount() * 100
		                );

		        refundRequest.put("amount", refundAmount);

		        // Refund payment
		        com.razorpay.Refund refund =
		                razorpayClient.payments.refund(
		                        paymentId,
		                        refundRequest
		                );

		        System.out.println(
		                "Refund ID: " + refund.get("id")
		        );

		        // Update order status
		        order.setStatus("REFUNDED");

		        return orderRepo.save(order);

		    } catch (RazorpayException e) {

		        e.printStackTrace();

		        throw new RuntimeException(
		                "Refund failed: " + e.getMessage()
		        );
		    }
		
	  
	}


		public List<Order1> getAllOrders1() {
			// TODO Auto-generated method stub
			return orderRepo.findAll();
		}

		
		public Order1 updateOrderStatus(
		        Integer orderId,
		        String newStatus) {

		    Order1 order = orderRepo.findById(orderId)
		            .orElseThrow(() ->
		                    new RuntimeException(
		                            "Order not found"
		                    )
		            );

		    String currentStatus = order.getStatus();

		    newStatus = newStatus.toUpperCase();

		    // PAID → PROCESSING
		    if ("PAID".equals(currentStatus)) {

		        if (!"PROCESSING".equals(newStatus)) {
		            throw new RuntimeException(
		                    "PAID order can only move to PROCESSING"
		            );
		        }
		    }

		    // PROCESSING → SHIPPED
		    else if ("PROCESSING".equals(currentStatus)) {

		        if (!"SHIPPED".equals(newStatus)) {
		            throw new RuntimeException(
		                    "PROCESSING order can only move to SHIPPED"
		            );
		        }
		    }

		    // SHIPPED → DELIVERED
		    else if ("SHIPPED".equals(currentStatus)) {

		        if (!"DELIVERED".equals(newStatus)) {
		            throw new RuntimeException(
		                    "SHIPPED order can only move to DELIVERED"
		            );
		        }
		    }

		    // DELIVERED cannot change
		    else if ("DELIVERED".equals(currentStatus)) {

		        throw new RuntimeException(
		                "Delivered order cannot be changed"
		        );
		    }

		    // Cancelled/refunded cannot change
		    else if ("CANCELLED".equals(currentStatus)
		            || "REFUNDED".equals(currentStatus)) {

		        throw new RuntimeException(
		                "Cancelled or refunded order cannot be changed"
		        );
		    }

		    else {

		        throw new RuntimeException(
		                "Invalid current order status: "
		                        + currentStatus
		        );
		    }

		    order.setStatus(newStatus);

		    return orderRepo.save(order);
		}
		
		
		
		
	
	

	
	 
}
