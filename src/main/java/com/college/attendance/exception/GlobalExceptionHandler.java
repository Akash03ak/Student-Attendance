package com.college.attendance.exception;

import java.util.NoSuchElementException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.mail.MailSendException;
import org.springframework.ui.Model;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@ControllerAdvice
public class GlobalExceptionHandler {
	
	private static final Logger log= LoggerFactory.getLogger(GlobalExceptionHandler.class);
	
	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public String handleInvalidParameter(MethodArgumentTypeMismatchException ex,Model model) {
		//model.addAttribute("message","Invalid URL parameter");
		return "hack";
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
		log.info("Mail connection: {}",ex.getMessage());
		return "error";
	}
	
	@ExceptionHandler(DataAccessException.class)
	public String dbconnection(DataAccessException ex,Model model) {
		model.addAttribute("message","Database is currently unavailable");
		log.info("Database error: {}", ex);
		return "error";
	}
	
	@ExceptionHandler(Exception.class)
	public String handleAll(Exception ex,Model model) {
		model.addAttribute("message","Something went wrong");
		log.warn("Info: {}", ex.getMessage());
		return "error";
	}
}
