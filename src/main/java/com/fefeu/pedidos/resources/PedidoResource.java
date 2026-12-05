package com.fefeu.pedidos.resources;

import java.net.URI;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.fefeu.pedidos.domain.Pedido;
import com.fefeu.pedidos.dto.PedidoDTO;
import com.fefeu.pedidos.dto.PedidoNewDTO;
import com.fefeu.pedidos.services.PedidoService;

@RestController
@RequestMapping(value="/pedidos")
public class PedidoResource {
	
	private final PedidoService service;

	public PedidoResource(PedidoService service) {
		this.service = service;
	}
	
	@RequestMapping(value="/{id}", method=RequestMethod.GET)
	public ResponseEntity<PedidoDTO> find(@PathVariable Integer id) {
		Pedido obj = service.find(id);
		return ResponseEntity.ok(new PedidoDTO(obj));
	}
	
	@RequestMapping(method=RequestMethod.POST)
	public ResponseEntity<Void> insert(@Valid @RequestBody PedidoNewDTO objDto){
		Pedido obj = service.insert(objDto);
		URI uri = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}").buildAndExpand(obj.getId()).toUri();
		return ResponseEntity.created(uri).build();
	}

}
