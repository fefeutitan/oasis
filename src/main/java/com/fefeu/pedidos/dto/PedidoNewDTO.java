package com.fefeu.pedidos.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public class PedidoNewDTO implements Serializable {
	private static final long serialVersionUID = 1L;

	@NotNull
	private Integer clienteId;
	@NotNull
	private Integer enderecoDeEntregaId;
	@NotNull
	@Valid
	private PagamentoNewDTO pagamento;
	@NotEmpty
	@Valid
	private List<ItemPedidoNewDTO> itens = new ArrayList<>();

	public Integer getClienteId() {
		return clienteId;
	}

	public void setClienteId(Integer clienteId) {
		this.clienteId = clienteId;
	}

	public Integer getEnderecoDeEntregaId() {
		return enderecoDeEntregaId;
	}

	public void setEnderecoDeEntregaId(Integer enderecoDeEntregaId) {
		this.enderecoDeEntregaId = enderecoDeEntregaId;
	}

	public PagamentoNewDTO getPagamento() {
		return pagamento;
	}

	public void setPagamento(PagamentoNewDTO pagamento) {
		this.pagamento = pagamento;
	}

	public List<ItemPedidoNewDTO> getItens() {
		return itens;
	}

	public void setItens(List<ItemPedidoNewDTO> itens) {
		this.itens = itens;
	}
}
