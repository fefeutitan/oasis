package com.fefeu.pedidos.dto;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "@type")
@JsonSubTypes({
	@JsonSubTypes.Type(value = PagamentoComCartaoNewDTO.class, name = "pagamentoComCartao"),
	@JsonSubTypes.Type(value = PagamentoComBoletoNewDTO.class, name = "pagamentoComBoleto")
})
public abstract class PagamentoNewDTO implements Serializable {
	private static final long serialVersionUID = 1L;
}
