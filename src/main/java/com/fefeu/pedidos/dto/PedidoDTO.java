package com.fefeu.pedidos.dto;

import java.io.Serializable;
import java.util.Date;

import com.fefeu.pedidos.domain.Pedido;

public class PedidoDTO implements Serializable {
	private static final long serialVersionUID = 1L;

	private Integer id;
	private Date instante;
	private Integer clienteId;
	private Integer enderecoDeEntregaId;

	public PedidoDTO() {
	}

	public PedidoDTO(Pedido pedido) {
		this.id = pedido.getId();
		this.instante = pedido.getInstante();
		this.clienteId = pedido.getCliente().getId();
		this.enderecoDeEntregaId = pedido.getEnderecoDeEntrega().getId();
	}

	public Integer getId() {
		return id;
	}

	public Date getInstante() {
		return instante;
	}

	public Integer getClienteId() {
		return clienteId;
	}

	public Integer getEnderecoDeEntregaId() {
		return enderecoDeEntregaId;
	}
}
