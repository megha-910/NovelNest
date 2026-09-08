package com.example.demo.entities;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;

@Entity
public class Cart {
	
	    @Id
	    @GeneratedValue(strategy = GenerationType.AUTO)
	    private Long id;

	    // User ↔ Cart
	    @OneToOne
	    private User user;

	    // Cart ↔ CartItem
	    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL)
	    private List<CartItem> items = new ArrayList<>();

		public Cart() {
			super();
			// TODO Auto-generated constructor stub
		}

		public Cart(Long id, User user, List<CartItem> items) {
			super();
			this.id = id;
			this.user = user;
			this.items = items;
		}

		public Long getId() {
			return id;
		}

		public void setId(Long id) {
			this.id = id;
		}

		public User getUser() {
			return user;
		}

		public void setUser(User user) {
			this.user = user;
		}

		public List<CartItem> getItems() {
			return items;
		}

		public void setItems(List<CartItem> items) {
			this.items = items;
		}

		@Override
		public String toString() {
			return "Cart [id=" + id + ", user=" + user + ", items=" + items + "]";
		}

		
	    

}
