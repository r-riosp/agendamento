package br.com.rriosp.portfolio.agendamento.controller;

import br.com.rriosp.portfolio.agendamento.dto.AgendamentoRequestDTO;
import br.com.rriosp.portfolio.agendamento.dto.AgendamentoResponseDTO;
import br.com.rriosp.portfolio.agendamento.service.AgendamentoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para o fluxo de agendamentos.
 * Expoe as operacoes de reserva para os clientes finais consumirem via Front-end (React).
 */
@RestController
@RequestMapping("/api/public/v1/agendamentos")
@RequiredArgsConstructor
public class AgendamentoController {

    private final AgendamentoService agendamentoService;

    /**
     * Endpoint para efetuar um novo agendamento com isolamento transacional estrito.
     * Valida o payload de entrada antes de repassar ao motor de disponibilidade.
     *
     * @param request Payload validado contendo os dados da intencao de agendamento.
     *
     * @return DTO contendo os dados do agendamento confirmado no banco de dados.
     */
    @PostMapping
    public ResponseEntity<AgendamentoResponseDTO> criarAgendamento(@RequestBody @Valid AgendamentoRequestDTO request) {
        AgendamentoResponseDTO response = agendamentoService.efetuarAgendamento(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}