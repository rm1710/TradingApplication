package com.trading.controller;

import static org.springframework.http.HttpStatus.ACCEPTED;
import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.HttpStatus.OK;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.trading.entity.UserEntity;
import com.trading.models.response.AuthResponseModel;
import com.trading.service.AuthUserService;

@RestController
@RequestMapping("/auth")
public class AuthController {

	@Autowired
	private final AuthUserService userService;

	public AuthController(AuthUserService userService) {
		this.userService = userService;
	}

	@PostMapping("/signup")
	public ResponseEntity<AuthResponseModel> register(@RequestBody UserEntity user) throws Exception {
		AuthResponseModel auth = userService.register(user);
		return new ResponseEntity<>(auth, CREATED);
	}
	
	@PostMapping("/signin")
	public ResponseEntity<AuthResponseModel> login(@RequestBody UserEntity user) throws Exception{
		AuthResponseModel auth= userService.signin(user);
		return new ResponseEntity<>(auth,ACCEPTED);

	}
	
	public ResponseEntity<AuthResponseModel> verifySigningOtp(@PathVariable String otp, @RequestParam String id) throws Exception{
		AuthResponseModel auth= userService.verifyOTP(otp,id);
		return new ResponseEntity<>(auth, OK);
	}
}
