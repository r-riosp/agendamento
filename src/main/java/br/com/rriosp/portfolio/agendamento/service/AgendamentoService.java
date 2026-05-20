package br.com.rriosp.portfolio.agendamento.service;

import br.com.rriosp.portfolio.agendamento.dto.AgendamentoRequestDTO;
import br.com.rriosp.portfolio.agendamento.dto.AgendamentoResponseDTO;
import br.com.rriosp.portfolio.agendamento.model.Agendamento;
import br.com.rriosp.portfolio.agendamento.model.ConfiguracaoHorario;
import br.com.rriosp.portfolio.agendamento.model.Prestador;
import br.com.rriosp.portfolio.agendamento.model.Servico;
import br.com.rriosp.portfolio.agendamento.repository.AgendamentoRepository;
import br.com.rriosp.portfolio.agendamento.repository.ConfiguracaoHorarioRepository;
import br.com.rriosp.portfolio.agendamento.repository.PrestadorRepository;
import br.com.rriosp.portfolio.agendamento.repository.ServicoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Servico responsavel pelas regras de negocio e orquestracao de agendamentos.
 * Implementa o motor de calculo de disponibilidade (Time Slots) e as regras de controle de concorrencia,
 * garantindo o encapsulamento de entidades atraves do uso de DTOs.
 */
@Service
@RequiredArgsConstructor
public class AgendamentoService {

    private final AgendamentoRepository agendamentoRepository;
    private final ConfiguracaoHorarioRepository configuracaoHorarioRepository;
    private final ServicoRepository servicoRepository;
    private final PrestadorRepository prestadorRepository;

    /**
     * Processa a busca de horarios livres para um prestador em uma data especifica.
     * Cruza a grade padrao do prestador com a duracao do servico e as reservas ativas.
     *
     * @param prestadorId Identificador unico do prestador de servicos.
     * @param servicoId   Identificador do servico desejado pelo cliente.
     * @param data        Data alvo para a qual a disponibilidade sera consultada.
     *
     * @return Lista contendo os horarios de inicio em que o servico pode ser agendado.
     */
    @Transactional(readOnly = true)
    public List<LocalTime> buscarHorariosDisponiveis(Long prestadorId, Long servicoId, LocalDate data) {
        Servico servico = servicoRepository.findById(servicoId)
                .orElseThrow(() -> new IllegalArgumentException("Servico nao encontrado no sistema."));

        ConfiguracaoHorario configuracao = configuracaoHorarioRepository
                .findByPrestadorIdAndDiaSemana(prestadorId, data.getDayOfWeek())
                .orElseThrow(() -> new IllegalArgumentException("O prestador nao possui configuracao de atendimento para este dia."));

        LocalDateTime inicioDoDia = data.atStartOfDay();
        LocalDateTime fimDoDia = data.atTime(LocalTime.MAX);

        List<Agendamento> agendamentosDoDia = agendamentoRepository
                .buscarAgendamentosPorPeriodo(prestadorId, inicioDoDia, fimDoDia);

        return calcularFatiasDeTempoLivres(configuracao, servico.getDuracaoMinutos(), data, agendamentosDoDia);
    }

    /**
     * Efetiva a reserva de um horario com isolamento transacional estrito.
     * Recebe um DTO validado, processa as travas pessimistas no banco de dados para evitar overbooking
     * e retorna um DTO de resposta seguro.
     *
     * @param requestPayload Objeto de transferencia de dados contendo as informacoes do agendamento.
     *
     * @return O DTO contendo os dados publicos do agendamento confirmado.
     */
    @Transactional
    public AgendamentoResponseDTO efetuarAgendamento(AgendamentoRequestDTO requestPayload) {
        Prestador prestador = prestadorRepository.findById(requestPayload.prestadorId())
                .orElseThrow(() -> new IllegalArgumentException("Prestador nao encontrado."));

        Servico servico = servicoRepository.findById(requestPayload.servicoId())
                .orElseThrow(() -> new IllegalArgumentException("Servico nao encontrado."));

        LocalDateTime dataHoraInicio = requestPayload.dataHoraInicio();
        LocalDateTime dataHoraFim = dataHoraInicio.plusMinutes(servico.getDuracaoMinutos());

        List<Agendamento> conflitos = agendamentoRepository
                .buscarAgendamentosConflitantesComLock(prestador.getId(), dataHoraInicio, dataHoraFim);

        if (!conflitos.isEmpty()) {
            throw new IllegalStateException("O horario selecionado ja foi reservado por outro cliente. Por favor, escolha outro slot.");
        }

        Agendamento novoAgendamento = Agendamento.builder()
                .prestador(prestador)
                .servico(servico)
                .nomeCliente(requestPayload.nomeCliente())
                .emailCliente(requestPayload.emailCliente())
                .dataHoraInicio(dataHoraInicio)
                .dataHoraFim(dataHoraFim)
                .status("CONFIRMADO")
                .build();

        Agendamento agendamentoSalvo = agendamentoRepository.save(novoAgendamento);

        return converterParaResponseDTO(agendamentoSalvo);
    }

    /**
     * Converte a entidade JPA recem-persistida em um objeto DTO para saida via API.
     *
     * @param agendamento Entidade persistida no banco de dados.
     *
     * @return O DTO mapeado.
     */
    private AgendamentoResponseDTO converterParaResponseDTO(Agendamento agendamento) {
        return new AgendamentoResponseDTO(
                agendamento.getId(),
                agendamento.getPrestador().getNome(),
                agendamento.getServico().getNome(),
                agendamento.getNomeCliente(),
                agendamento.getEmailCliente(),
                agendamento.getDataHoraInicio(),
                agendamento.getDataHoraFim(),
                agendamento.getStatus()
        );
    }

    /**
     * Motor interno de calculo que gera iterativamente os blocos de tempo elegiveis e filtra
     * aqueles que apresentam intersecao com compromissos ja registrados na base de dados.
     *
     * @param configuracao      A grade de horario padrao de atendimento do dia.
     * @param duracaoMinutos    A duracao total do servico selecionado.
     * @param data              A data especifica do agendamento.
     * @param agendamentosDoDia Lista de reservas previamente efetivadas e confirmadas.
     *
     * @return Lista de horarios (Time Slots) purificada e livre de conflitos.
     */
    private List<LocalTime> calcularFatiasDeTempoLivres(ConfiguracaoHorario configuracao, Integer
            duracaoMinutos, LocalDate data, List<Agendamento> agendamentosDoDia) {
        List<LocalTime> horariosDisponiveis = new ArrayList<>();
        LocalTime horarioAtual = configuracao.getHoraInicio();
        LocalTime limiteFinal = configuracao.getHoraFim();

        while (horarioAtual.plusMinutes(duracaoMinutos).isBefore(limiteFinal) || horarioAtual.plusMinutes(duracaoMinutos).equals(limiteFinal)) {
            LocalDateTime slotInicio = data.atTime(horarioAtual);
            LocalDateTime slotFim = slotInicio.plusMinutes(duracaoMinutos);

            boolean temConflito = agendamentosDoDia.stream().anyMatch(agendamento ->
                    slotInicio.isBefore(agendamento.getDataHoraFim()) && slotFim.isAfter(agendamento.getDataHoraInicio())
            );

            if (!temConflito) {
                horariosDisponiveis.add(horarioAtual);
            }

            horarioAtual = horarioAtual.plusMinutes(duracaoMinutos);
        }

        return horariosDisponiveis;
    }
}