package com.fefeu.pedidos.config;

import java.text.ParseException;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.mail.javamail.JavaMailSender;
import org.thymeleaf.TemplateEngine;

import com.fefeu.pedidos.services.DBService;
import com.fefeu.pedidos.services.EmailService;
import com.fefeu.pedidos.services.MockEmailService;

@Configuration
@Profile("test")
public class TestConfig {
	
	private final DBService dbService;

	public TestConfig(DBService dbService) {
		this.dbService = dbService;
	}
	
	@Bean
	public boolean instantiateDatabase() throws ParseException {
		dbService.instantiateTestDatabase();
		return true;
	}
	
	@Bean
	public EmailService emailService(TemplateEngine templateEngine, JavaMailSender javaMailSender) {
		return new MockEmailService(templateEngine, javaMailSender);
	}

}
