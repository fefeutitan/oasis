package com.fefeu.pedidos.resources;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PedidoResourceInputIntegrationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void shouldCreateOrderFromInputDto() throws Exception {
		String body = """
				{
				  "clienteId": 1,
				  "enderecoDeEntregaId": 1,
				  "pagamento": {
				    "@type": "pagamentoComCartao",
				    "numeroDeParcelas": 6
				  },
				  "itens": [
				    {"produtoId": 1, "quantidade": 1}
				  ]
				}
				""";

		mockMvc.perform(post("/pedidos")
					.with(user("test-user"))
					.contentType(MediaType.APPLICATION_JSON)
					.content(body))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", containsString("/pedidos/")));
	}

	@Test
	void shouldRejectOrderWithoutItemsAndPayment() throws Exception {
		String body = """
				{
				  "clienteId": 1,
				  "enderecoDeEntregaId": 1,
				  "itens": []
				}
				""";

		mockMvc.perform(post("/pedidos")
					.with(user("test-user"))
					.contentType(MediaType.APPLICATION_JSON)
					.content(body))
				.andExpect(status().isBadRequest());
	}
}
