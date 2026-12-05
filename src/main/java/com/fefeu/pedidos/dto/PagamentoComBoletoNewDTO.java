package com.fefeu.pedidos.dto;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.NotNull;

public class PagamentoComBoletoNewDTO extends PagamentoNewDTO {
	private static final long serialVersionUID = 1L;

	@NotNull
	@JsonFormat(pattern = "dd/MM/yyyy")
	private Date dataVencimento;

	public Date getDataVencimento() {
		return dataVencimento;
	}

	public void setDataVencimento(Date dataVencimento) {
		this.dataVencimento = dataVencimento;
	}
}
