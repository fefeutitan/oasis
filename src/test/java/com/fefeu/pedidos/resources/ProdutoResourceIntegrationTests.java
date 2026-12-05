package com.fefeu.pedidos.resources;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProdutoResourceIntegrationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void shouldFindProductByIdWithoutAuthentication() throws Exception {
		mockMvc.perform(get("/produtos/1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nome").value("Computador"))
				.andExpect(jsonPath("$.preco").value(2000.0))
				.andExpect(jsonPath("$.categorias").doesNotExist());
	}

	@Test
	void shouldSearchProductsByNameWithoutAuthentication() throws Exception {
		mockMvc.perform(get("/produtos")
					.param("nome", "Computador")
					.param("categorias", "1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalElements").value(1))
				.andExpect(jsonPath("$.content[0].nome").value("Computador"));
	}
}
