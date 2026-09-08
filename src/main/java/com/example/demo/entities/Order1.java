package com.example.demo.entities;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

@Entity
public class Order1 {
	
	    @Id
	    @GeneratedValue(strategy = GenerationType.AUTO)
	    private Long id;

	    private double totalAmount;

	    private String status;

	    // User ↔ Order
	    @ManyToOne
	    private User user;

	    // Order ↔ OrderItem
	    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
	    private List<OrderItem> items = new ArrayList<>();

		public Order1() {
			super();
			// TODO Auto-generated constructor stub
		}

		public Order1(Long id, double totalAmount, String status, User user, List<OrderItem> items) {
			super();
			this.id = id;
			this.totalAmount = totalAmount;
			this.status = status;
			this.user = user;
			this.items = items;
		}
		

		public Long getId() {
			return id;
		}

		public void setId(Long id) {
			this.id = id;
		}

		public double getTotalAmount() {
			return totalAmount;
		}

		public void setTotalAmount(double totalAmount) {
			this.totalAmount = totalAmount;
		}

		public String getStatus() {
			return status;
		}

		public void setStatus(String status) {
			this.status = status;
		}

		public User getUser() {
			return user;
		}

		public void setUser(User user) {
			this.user = user;
		}

		public List<OrderItem> getItems() {
			return items;
		}

		public void setItems(List<OrderItem> items) {
			this.items = items;
		}

		@Override
		public String toString() {
			return "Order [id=" + id + ", totalAmount=" + totalAmount + ", status=" + status + ", user=" + user
					+ ", items=" + items + "]";
		}
	    
	    

}
