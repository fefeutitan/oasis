package com.fefeu.pedidos.resources;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;

@RunWith(SpringRunner.class)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class CategoriaResourceIntegrationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	public void shouldListCategoriesWithoutAuthentication() throws Exception {
		mockMvc.perform(get("/categorias"))
				.andExpect(status().isOk());
	}

	@Test
	public void shouldPageCategoriesWithoutAuthentication() throws Exception {
		mockMvc.perform(get("/categorias/page"))
				.andExpect(status().isOk());
	}
}
