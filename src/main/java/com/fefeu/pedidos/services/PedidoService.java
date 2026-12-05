package com.fefeu.pedidos.services;

import java.util.Date;
import java.util.Optional;

import jakarta.validation.Valid;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fefeu.pedidos.domain.ItemPedido;
import com.fefeu.pedidos.domain.Cliente;
import com.fefeu.pedidos.domain.Endereco;
import com.fefeu.pedidos.domain.PagamentoComCartao;
import com.fefeu.pedidos.domain.PagamentoComBoleto;
import com.fefeu.pedidos.domain.Pedido;
import com.fefeu.pedidos.domain.Produto;
import com.fefeu.pedidos.domain.enums.EstadoPagamento;
import com.fefeu.pedidos.dto.ItemPedidoNewDTO;
import com.fefeu.pedidos.dto.PagamentoComBoletoNewDTO;
import com.fefeu.pedidos.dto.PagamentoComCartaoNewDTO;
import com.fefeu.pedidos.dto.PagamentoNewDTO;
import com.fefeu.pedidos.dto.PedidoNewDTO;
import com.fefeu.pedidos.repositories.ItemPedidoRepository;
import com.fefeu.pedidos.repositories.EnderecoRepository;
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
	private final EnderecoRepository enderecoRepository;
	private final ClienteService clienteService;
	private final EmailService emailService;

	public PedidoService(PedidoRepository repo, BoletoService boletoService,
			PagamentoRepository pagamentoRepository, ProdutoService produtoService,
			ItemPedidoRepository itemPedidoRepository, EnderecoRepository enderecoRepository,
			ClienteService clienteService,
			EmailService emailService) {
		this.repo = repo;
		this.boletoService = boletoService;
		this.pagamentoRepository = pagamentoRepository;
		this.produtoService = produtoService;
		this.itemPedidoRepository = itemPedidoRepository;
		this.enderecoRepository = enderecoRepository;
		this.clienteService = clienteService;
		this.emailService = emailService;
	}
	
	public Pedido find(Integer id) {
		Optional<Pedido> obj = repo.findById(id);
		return obj.orElseThrow(() -> new ObjectNotFoundException(
				"Objeto nÃ£o encontrado! Id: " + id + ", Tipo: " + Pedido.class.getName()));
	}

	@Transactional
	public Pedido insert(@Valid PedidoNewDTO dto) {
		return insert(fromDTO(dto));
	}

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

	private Pedido fromDTO(PedidoNewDTO dto) {
		Pedido pedido = new Pedido();
		pedido.setCliente(new Cliente(dto.getClienteId(), null, null, null, null));
		Endereco endereco = enderecoRepository.findById(dto.getEnderecoDeEntregaId())
				.orElseThrow(() -> new ObjectNotFoundException(
					"Endereço não encontrado! Id: " + dto.getEnderecoDeEntregaId()));
		pedido.setEnderecoDeEntrega(endereco);
		pedido.setPagamento(fromPagamentoDTO(dto.getPagamento(), pedido));
		for (ItemPedidoNewDTO itemDto : dto.getItens()) {
			Produto produto = new Produto();
			produto.setId(itemDto.getProdutoId());
			pedido.getItens().add(new ItemPedido(pedido, produto, 0.0, itemDto.getQuantidade(), 0.0));
		}
		return pedido;
	}

	private com.fefeu.pedidos.domain.Pagamento fromPagamentoDTO(PagamentoNewDTO dto, Pedido pedido) {
		if (dto instanceof PagamentoComCartaoNewDTO) {
			PagamentoComCartaoNewDTO cartao = (PagamentoComCartaoNewDTO) dto;
			return new PagamentoComCartao(null, null, pedido, cartao.getNumeroDeParcelas());
		}
		if (dto instanceof PagamentoComBoletoNewDTO) {
			PagamentoComBoletoNewDTO boleto = (PagamentoComBoletoNewDTO) dto;
			return new PagamentoComBoleto(null, null, pedido, boleto.getDataVencimento(), null);
		}
		throw new IllegalArgumentException("Tipo de pagamento não suportado");
	}

}
