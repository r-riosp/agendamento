package br.com.rriosp.portfolio.agendamento.controller;

import br.com.rriosp.portfolio.agendamento.dto.AgendamentoRequestDTO;
import br.com.rriosp.portfolio.agendamento.dto.AgendamentoResponseDTO;
import br.com.rriosp.portfolio.agendamento.service.AgendamentoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;

/**
 * Suite de testes para a camada de apresentacao (Controller) de agendamentos.
 * Valida o roteamento HTTP, desserializacao de JSON e aplicacao de regras de validacao estrutural.
 */
@WebMvcTest(AgendamentoController.class)
@AutoConfigureMockMvc(addFilters = false)
public class AgendamentoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AgendamentoService agendamentoService;

    /**
     * Valida o processamento bem-sucedido de uma requisicao HTTP POST valida.
     */
    @Test
    @DisplayName("Deve retornar status 201 Created ao receber um payload valido")
    public void criarAgendamento_ComPayloadValido_DeveRetornarCreated() throws Exception {
        Long prestadorId = 1L;
        Long servicoId = 1L;
        LocalDateTime inicio = LocalDateTime.now().plusDays(2);

        AgendamentoRequestDTO request = new AgendamentoRequestDTO(
                prestadorId, servicoId, "John Doe", "john@email.com", inicio
        );

        AgendamentoResponseDTO response = new AgendamentoResponseDTO(
                UUID.randomUUID(), "Prestador A", "Servico B", "John Doe", "john@email.com", inicio, inicio.plusMinutes(30), "CONFIRMADO"
        );

        Mockito.when(agendamentoService.efetuarAgendamento(any(AgendamentoRequestDTO.class))).thenReturn(response);

        mockMvc.perform(MockMvcRequestBuilders.post("/api/public/v1/agendamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.nomeCliente").value("John Doe"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.status").value("CONFIRMADO"));
    }

    /**
     * Valida a interceptacao de dados invalidos pelo Jakarta Validation.
     */
    @Test
    @DisplayName("Deve retornar erro 400 Bad Request se o email fornecido for invalido")
    public void criarAgendamento_ComEmailInvalido_DeveRetornarBadRequest() throws Exception {
        AgendamentoRequestDTO requestInvalido = new AgendamentoRequestDTO(
                1L, 1L, "John Doe", "email-invalido-sem-arroba", LocalDateTime.now().plusDays(2)
        );

        mockMvc.perform(MockMvcRequestBuilders.post("/api/public/v1/agendamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestInvalido)))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }
}