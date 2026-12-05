package com.fefeu.pedidos.services;

import java.util.Date;
import java.util.Optional;

import jakarta.validation.Valid;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fefeu.pedidos.domain.ItemPedido;
import com.fefeu.pedidos.domain.PagamentoComBoleto;
import com.fefeu.pedidos.domain.Pedido;
import com.fefeu.pedidos.domain.enums.EstadoPagamento;
import com.fefeu.pedidos.repositories.ItemPedidoRepository;
import com.fefeu.pedidos.repositories.PagamentoRepository;
import com.fefeu.pedidos.repositories.PedidoRepository;
import com.fefeu.pedidos.services.exceptions.ObjectNotFoundException;

@Service
public class PedidoService {
	
	private final PedidoRepository repo;
	private final BoletoService boletoService;
	private final PagamentoRepository pagamentoRepository;
	private final ProdutoService produtoService;
	private final ItemPedidoRepository itemPedidoRepository;
	private final ClienteService clienteService;
	private final EmailService emailService;

	public PedidoService(PedidoRepository repo, BoletoService boletoService,
			PagamentoRepository pagamentoRepository, ProdutoService produtoService,
			ItemPedidoRepository itemPedidoRepository, ClienteService clienteService,
			EmailService emailService) {
		this.repo = repo;
		this.boletoService = boletoService;
		this.pagamentoRepository = pagamentoRepository;
		this.produtoService = produtoService;
		this.itemPedidoRepository = itemPedidoRepository;
		this.clienteService = clienteService;
		this.emailService = emailService;
	}
	
	public Pedido find(Integer id) {
		Optional<Pedido> obj = repo.findById(id);
		return obj.orElseThrow(() -> new ObjectNotFoundException(
				"Objeto nÃ£o encontrado! Id: " + id + ", Tipo: " + Pedido.class.getName()));
	}

	@Transactional
	public @Valid Pedido insert(@Valid Pedido obj) {
		obj.setId(null);
		obj.setInstante(new Date());
		obj.setCliente(clienteService.find(obj.getCliente().getId()));
		obj.getPagamento().setEstado(EstadoPagamento.PENDENTE);
		obj.getPagamento().setPedido(obj);
		if (obj.getPagamento() instanceof PagamentoComBoleto) {
			PagamentoComBoleto pagto = (PagamentoComBoleto) obj.getPagamento();
			boletoService.preencherPagamentoComBoleto(pagto, obj.getInstante());
		}
		obj = repo.save(obj);
		pagamentoRepository.save(obj.getPagamento());
		for(ItemPedido ip : obj.getItens()) {
			ip.setDesconto(0.0);
			ip.setProduto(produtoService.find(ip.getProduto().getId()));
			ip.setPreco(ip.getProduto().getPreco());
			ip.setPedido(obj);
		}
		itemPedidoRepository.saveAll(obj.getItens());
		emailService.sendOrderConfirmationHtmlEmail(obj);
		return obj;
	}

}
