package com.fefeu.pedidos.dto;

import java.io.Serializable;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class ItemPedidoNewDTO implements Serializable {
	private static final long serialVersionUID = 1L;

	@NotNull
	private Integer produtoId;
	@NotNull
	@Min(1)
	private Integer quantidade;

	public Integer getProdutoId() {
		return produtoId;
	}

	public void setProdutoId(Integer produtoId) {
		this.produtoId = produtoId;
	}

	public Integer getQuantidade() {
		return quantidade;
	}

	public void setQuantidade(Integer quantidade) {
		this.quantidade = quantidade;
	}
}
