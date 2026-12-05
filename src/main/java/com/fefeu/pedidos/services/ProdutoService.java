package com.fefeu.pedidos.services;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Service;

import com.fefeu.pedidos.domain.Categoria;
import com.fefeu.pedidos.domain.Produto;
import com.fefeu.pedidos.repositories.CategoriaRepository;
import com.fefeu.pedidos.repositories.ProdutoRepository;
import com.fefeu.pedidos.services.exceptions.ObjectNotFoundException;

@Service
public class ProdutoService {
	
	private final ProdutoRepository repo;
	private final CategoriaRepository categoriaRepository;

	public ProdutoService(ProdutoRepository repo, CategoriaRepository categoriaRepository) {
		this.repo = repo;
		this.categoriaRepository = categoriaRepository;
	}
	
	public Produto find(Integer id) {
		Optional<Produto> obj = repo.findById(id);
		return obj.orElseThrow(() -> new ObjectNotFoundException(
				"Objeto não encontrado! Id: " + id + ", Tipo: " + Produto.class.getName()));
	}
	
	public Page<Produto> search(String nome, List<Integer> ids, Integer page, Integer linesPerPage, String orderBy, String direction){
		PageRequest pageRequest = PageRequest.of(page, linesPerPage, Direction.valueOf(direction), orderBy);
		List<Categoria> categorias = categoriaRepository.findAllById(ids);
		return repo.findDistinctByNomeContainingAndCategoriasIn(nome, categorias, pageRequest);
		
	}

}
