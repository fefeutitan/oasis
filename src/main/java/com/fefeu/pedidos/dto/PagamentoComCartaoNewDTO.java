package com.fefeu.pedidos.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class PagamentoComCartaoNewDTO extends PagamentoNewDTO {
	private static final long serialVersionUID = 1L;

	@NotNull
	@Min(1)
	private Integer numeroDeParcelas;

	public Integer getNumeroDeParcelas() {
		return numeroDeParcelas;
	}

	public void setNumeroDeParcelas(Integer numeroDeParcelas) {
		this.numeroDeParcelas = numeroDeParcelas;
	}
}
