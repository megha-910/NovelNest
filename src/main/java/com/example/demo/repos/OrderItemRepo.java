package com.example.demo.repos;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entities.OrderItem;

@Repository
public interface OrderItemRepo extends JpaRepository<OrderItem,Integer>{
	 
	List<OrderItem> findByOrderId(int orderId);
}
