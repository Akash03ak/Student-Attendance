package com.college.attendance.exception;

import java.util.NoSuchElementException;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.mail.MailSendException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public String handleInvalidParameter(MethodArgumentTypeMismatchException ex,Model model) {
		model.addAttribute("message", "Invalid request parameter");
		return "error";
	}
	
	@ExceptionHandler(MissingServletRequestParameterException.class)
	public String missingparameter(MissingServletRequestParameterException ex,Model model) {
		model.addAttribute("message", "Required parameter is missing");
		return "error";
	}
	
	@ExceptionHandler(DataIntegrityViolationException.class)
	public String dataIntegrity(DataIntegrityViolationException ex,Model model) {
		model.addAttribute("message", "Duplicate data. Please use different values");
		return "error";
	}
	
	@ExceptionHandler(NoSuchElementException.class)
	public String elementNotFound(NoSuchElementException ex, Model model) {
		model.addAttribute("message", "Entity Not Found");
		return "error";
	}
	
	@ExceptionHandler(MailSendException.class)
	public String mailConnection(MailSendException ex,Model model) {
		model.addAttribute("message", "something went wrong, Internal error");
		log.info("Mail connection: {} \n\n",ex.getMessage());
		return "error";
	}
	
	@ExceptionHandler(DataAccessException.class)
	public String dbconnection(DataAccessException ex,Model model) {
		model.addAttribute("message","Database is currently unavailable");
		log.error("Database error: {} \n\n", ex.getMessage());
		return "error";
	}

	/** Browsers and developer tools probe optional well-known endpoints; missing files are ordinary 404s. */
	@ExceptionHandler(NoResourceFoundException.class)
	@ResponseBody
	public ResponseEntity<Void> resourceNotFound(NoResourceFoundException ex) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
	}
	
	@ExceptionHandler(Exception.class)
	public String handleAll(Exception ex,Model model) {
		model.addAttribute("message","Something went wrong");
		log.error("Unhandled request error", ex);
		return "error";
	}
}
