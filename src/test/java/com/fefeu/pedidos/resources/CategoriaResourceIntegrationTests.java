package com.fefeu.pedidos.resources;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class CategoriaResourceIntegrationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	public void shouldListCategoriesWithoutAuthentication() throws Exception {
		mockMvc.perform(get("/categorias"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(7)))
				.andExpect(jsonPath("$[0].nome").value("Informática"));
	}

	@Test
	public void shouldPageCategoriesWithoutAuthentication() throws Exception {
		mockMvc.perform(get("/categorias/page"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalElements").value(7));
	}

	@Test
	public void shouldFindCategoryAsDtoWithoutAuthentication() throws Exception {
		mockMvc.perform(get("/categorias/1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nome").value("Informática"))
				.andExpect(jsonPath("$.produtos").doesNotExist());
	}
}
