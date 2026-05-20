package br.com.rriosp.portfolio.agendamento.service;

import br.com.rriosp.portfolio.agendamento.dto.AgendamentoRequestDTO;
import br.com.rriosp.portfolio.agendamento.dto.AgendamentoResponseDTO;
import br.com.rriosp.portfolio.agendamento.model.Agendamento;
import br.com.rriosp.portfolio.agendamento.model.Prestador;
import br.com.rriosp.portfolio.agendamento.model.Servico;
import br.com.rriosp.portfolio.agendamento.repository.AgendamentoRepository;
import br.com.rriosp.portfolio.agendamento.repository.ConfiguracaoHorarioRepository;
import br.com.rriosp.portfolio.agendamento.repository.PrestadorRepository;
import br.com.rriosp.portfolio.agendamento.repository.ServicoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Suite de testes unitarios para a classe AgendamentoService.
 * Valida o comportamento do motor de reservas e as regras de controle de concorrencia.
 */
@ExtendWith(MockitoExtension.class)
public class AgendamentoServiceTest {

    @Mock
    private AgendamentoRepository agendamentoRepository;

    @Mock
    private ConfiguracaoHorarioRepository configuracaoHorarioRepository;

    @Mock
    private ServicoRepository servicoRepository;

    @Mock
    private PrestadorRepository prestadorRepository;

    @InjectMocks
    private AgendamentoService agendamentoService;

    /**
     * Valida o fluxo de sucesso na criacao de um agendamento quando nao ha conflitos de horario.
     */
    @Test
    @DisplayName("Deve efetuar um agendamento com sucesso quando o horario estiver livre")
    public void efetuarAgendamento_ComSucesso() {
        Long prestadorId = 1L;
        Long servicoId = 1L;
        LocalDateTime inicio = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0);

        AgendamentoRequestDTO request = new AgendamentoRequestDTO(
                prestadorId, servicoId, "Cliente Teste", "cliente@teste.com", inicio
        );

        Prestador prestador = Prestador.builder().id(prestadorId).nome("Profissional Teste").build();
        Servico servico = Servico.builder().id(servicoId).nome("Consultoria").duracaoMinutos(60).build();

        Agendamento agendamentoSalvo = Agendamento.builder()
                .id(UUID.randomUUID())
                .prestador(prestador)
                .servico(servico)
                .nomeCliente("Cliente Teste")
                .emailCliente("cliente@teste.com")
                .dataHoraInicio(inicio)
                .dataHoraFim(inicio.plusMinutes(60))
                .status("CONFIRMADO")
                .build();

        when(prestadorRepository.findById(prestadorId)).thenReturn(Optional.of(prestador));
        when(servicoRepository.findById(servicoId)).thenReturn(Optional.of(servico));
        when(agendamentoRepository.buscarAgendamentosConflitantesComLock(
                prestadorId, inicio, inicio.plusMinutes(60))).thenReturn(Collections.emptyList());
        when(agendamentoRepository.save(any(Agendamento.class))).thenReturn(agendamentoSalvo);

        AgendamentoResponseDTO response = agendamentoService.efetuarAgendamento(request);

        assertNotNull(response);
        assertEquals("CONFIRMADO", response.status());
        assertEquals("Cliente Teste", response.nomeCliente());
        verify(agendamentoRepository, Mockito.times(1)).save(any(Agendamento.class));
    }

    /**
     * Valida o lancamento de excecao e o bloqueio da reserva quando e detectado um overbooking.
     */
    @Test
    @DisplayName("Deve lancar IllegalStateException quando houver conflito de horario (Overbooking)")
    public void efetuarAgendamento_ComConflito_DeveLancarExcecao() {
        Long prestadorId = 1L;
        Long servicoId = 1L;
        LocalDateTime inicio = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0);

        AgendamentoRequestDTO request = new AgendamentoRequestDTO(
                prestadorId, servicoId, "Cliente Teste", "cliente@teste.com", inicio
        );

        Prestador prestador = Prestador.builder().id(prestadorId).nome("Profissional Teste").build();
        Servico servico = Servico.builder().id(servicoId).nome("Consultoria").duracaoMinutos(60).build();

        Agendamento agendamentoExistente = Agendamento.builder().id(UUID.randomUUID()).build();

        when(prestadorRepository.findById(prestadorId)).thenReturn(Optional.of(prestador));
        when(servicoRepository.findById(servicoId)).thenReturn(Optional.of(servico));
        when(agendamentoRepository.buscarAgendamentosConflitantesComLock(
                prestadorId, inicio, inicio.plusMinutes(60))).thenReturn(List.of(agendamentoExistente));

        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            agendamentoService.efetuarAgendamento(request);
        });

        assertEquals("O horario selecionado ja foi reservado por outro cliente. Por favor, escolha outro slot.", exception.getMessage());
        verify(agendamentoRepository, Mockito.never()).save(any(Agendamento.class));
    }
}