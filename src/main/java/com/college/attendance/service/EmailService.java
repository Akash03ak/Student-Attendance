package com.college.attendance.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;


@Service
public class EmailService {

	private final JavaMailSender mailsender;

    public EmailService(JavaMailSender mailsender) {
        this.mailsender = mailsender;
    }

    public void sendOtp(String to,String subject,String text) throws Exception{
		SimpleMailMessage message= new SimpleMailMessage();
		
		message.setTo(to);
		message.setSubject(subject);
		message.setText(text);
		mailsender.send(message);
	}
}
