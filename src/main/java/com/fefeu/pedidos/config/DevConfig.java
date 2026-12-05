package com.fefeu.pedidos.config;

import java.text.ParseException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.mail.MailSender;
import org.springframework.mail.javamail.JavaMailSender;
import org.thymeleaf.TemplateEngine;

import com.fefeu.pedidos.services.DBService;
import com.fefeu.pedidos.services.EmailService;
import com.fefeu.pedidos.services.SmtpEmailService;

@Configuration
@Profile("dev")
public class DevConfig {
	
	private final DBService dbService;
	private final String strategy;

	public DevConfig(DBService dbService, @Value("${spring.jpa.hibernate.ddl-auto}") String strategy) {
		this.dbService = dbService;
		this.strategy = strategy;
	}
	
	@Bean
	public boolean instantiateDatabase() throws ParseException {
		
		if(!"create".equals(strategy)) {
			return false;
		}
		
		dbService.instantiateTestDatabase();
		return true;
	}
	
	@Bean
	public EmailService emailService(MailSender mailSender, JavaMailSender javaMailSender,
			TemplateEngine templateEngine) {
		return new SmtpEmailService(mailSender, javaMailSender, templateEngine);
	}

}
