package com.example.demo.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/novel")
public class NovelController {

	@GetMapping("/nprofile")
	public String userProfile() {
		return "Welcome Novel";
	}
	
	@GetMapping("/nhome")
	public String NovelDashboard() {
		return "Welcome Novel dashboard";
	}
}
