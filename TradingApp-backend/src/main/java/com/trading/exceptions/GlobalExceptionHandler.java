package com.trading.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.trading.models.response.ApiResponseModel;

@RestControllerAdvice
public class GlobalExceptionHandler {
	
	@ExceptionHandler(EmailAlreadyExistsException.class)
	public ResponseEntity<ApiResponseModel> handleEmailAlreadyExists(EmailAlreadyExistsException ex) {

		ApiResponseModel response = new ApiResponseModel();

		response.setMessage(ex.getMessage());

		return new ResponseEntity<>(response, HttpStatus.CONFLICT);
	}

}
