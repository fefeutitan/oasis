package com.fefeu.pedidos.resources;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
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
class ClientePedidoResourceIntegrationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void shouldFindClientAsDto() throws Exception {
		mockMvc.perform(get("/clientes/1").with(user("test-user")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nome").value("Maria Silva"))
				.andExpect(jsonPath("$.enderecos").doesNotExist())
				.andExpect(jsonPath("$.pedidos").doesNotExist());
	}

	@Test
	void shouldFindOrderAsDto() throws Exception {
		mockMvc.perform(get("/pedidos/1").with(user("test-user")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.clienteId").value(1))
				.andExpect(jsonPath("$.enderecoDeEntregaId").value(1))
				.andExpect(jsonPath("$.itens").doesNotExist())
				.andExpect(jsonPath("$.pagamento").doesNotExist());
	}
}
