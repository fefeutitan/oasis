package com.fefeu.pedidos.services.validation;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import org.springframework.web.servlet.HandlerMapping;

import com.fefeu.pedidos.domain.Cliente;
import com.fefeu.pedidos.dto.ClienteDTO;
import com.fefeu.pedidos.repositories.ClienteRepository;
import com.fefeu.pedidos.resources.exceptions.FieldMessage;

public class ClienteUpdateValidator implements ConstraintValidator<ClienteUpdate, ClienteDTO> {
	
	private final HttpServletRequest request;
	private final ClienteRepository repo;

	public ClienteUpdateValidator(HttpServletRequest request, ClienteRepository repo) {
		this.request = request;
		this.repo = repo;
	}
	
	@Override
	public void initialize(ClienteUpdate ann) {
	}

	@Override
	public boolean isValid(ClienteDTO objDto, ConstraintValidatorContext context) {
		
		@SuppressWarnings("unchecked")
		Map<String, String> map = (Map<String, String>) request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
		Integer uriId = Integer.parseInt(map.get("id"));		
				
		List<FieldMessage> list = new ArrayList<>();
				
		Cliente aux = repo.findByEmail(objDto.getEmail());
		if(aux != null && !aux.getId().equals(uriId)) {
			list.add(new FieldMessage("email", "Email jÃ¡ existente"));
		}
		
		for (FieldMessage e : list) {
			context.disableDefaultConstraintViolation();
			context.buildConstraintViolationWithTemplate(e.getMessage()).addPropertyNode(e.getFieldName())
					.addConstraintViolation();
		}
		return list.isEmpty();
	}
}
