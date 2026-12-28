package com.mayank.Event.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import com.mayank.Event.domain.dto.ErrorDto;
import com.mayank.Event.exceptions.EventNotFoundException;
import com.mayank.Event.exceptions.EventUpdateException;
import com.mayank.Event.exceptions.TicketTypeNotFoundException;
import com.mayank.Event.exceptions.UserNotFoundException;

import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
	
	@ExceptionHandler(EventUpdateException.class)
	public ResponseEntity<ErrorDto> handleEventUpdateExceptionException(EventUpdateException ex){
		log.error("Caught EventUpdateException", ex);
		ErrorDto err = new ErrorDto();
		String message = ex.getMessage();
		err.setError(message == null || message.isBlank() ? "Unable to update Event" : message);
		return new ResponseEntity<ErrorDto>(err,HttpStatus.BAD_REQUEST);
	}
	
	@ExceptionHandler(TicketTypeNotFoundException.class)
	public ResponseEntity<ErrorDto> handleTicketTypeNotFoundException(TicketTypeNotFoundException ex){
		log.error("Caught TicketTypeNotFoundException", ex);
		ErrorDto err = new ErrorDto();
		err.setError("Ticket type Not found");
		return new ResponseEntity<ErrorDto>(err,HttpStatus.BAD_REQUEST);
	}
	
	@ExceptionHandler(EventNotFoundException.class)
	public ResponseEntity<ErrorDto> handleEventNotFoundException(EventNotFoundException ex){
		log.error("Caught EventNotFoundException", ex);
		ErrorDto err = new ErrorDto();
		err.setError("Event Not found");
		return new ResponseEntity<ErrorDto>(err,HttpStatus.BAD_REQUEST);
	}
	
	@ExceptionHandler(UserNotFoundException.class)
	public ResponseEntity<ErrorDto> handleUserNotFoundException(UserNotFoundException ex){
		log.error("Caught UserNotFoundException", ex);
		ErrorDto err = new ErrorDto();
		err.setError("User Not found");
		return new ResponseEntity<ErrorDto>(err,HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorDto> handleMethodArguementNotValidException(MethodArgumentNotValidException ex){
		log.error("Caught exception", ex);
		
		BindingResult bindingResult = ex.getBindingResult();
		List<FieldError> errors = bindingResult.getFieldErrors();
		
		String errorMsg = errors.stream().findFirst().map(
				error -> 
							error.getField() + ": "+ error.getDefaultMessage())
		.orElse("Validation error occured");
		
		ErrorDto err = new ErrorDto();
		err.setError(errorMsg);
		return new ResponseEntity<ErrorDto>(err,HttpStatus.BAD_REQUEST);
	}
	
	
	@ExceptionHandler(ConstraintViolationException.class)
	public ResponseEntity<ErrorDto> handleConstraintViolation(ConstraintViolationException ex){
		log.error("Caught exception", ex);
		
		String errorMsg = ex.getConstraintViolations().stream().findFirst().map(
				violation -> 
					violation.getPropertyPath() + ": "+ violation.getMessage()
				
				).orElse("Contraint Violation Occured");
		
		ErrorDto err = new ErrorDto();
		err.setError(errorMsg);
		return new ResponseEntity<ErrorDto>(err,HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(ResponseStatusException.class)
	public ResponseEntity<ErrorDto> handleResponseStatusException(ResponseStatusException ex) {
		ErrorDto error = new ErrorDto();
		error.setError(ex.getReason() == null ? "Request failed" : ex.getReason());
		return ResponseEntity.status(ex.getStatusCode()).body(error);
	}
	
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorDto> handleException(Exception ex){
		log.error("Caught exception", ex);
		ErrorDto err = new ErrorDto();
		err.setError("An Unknown error Occured");
		return new ResponseEntity<ErrorDto>(err,HttpStatus.INTERNAL_SERVER_ERROR);
	}
}
