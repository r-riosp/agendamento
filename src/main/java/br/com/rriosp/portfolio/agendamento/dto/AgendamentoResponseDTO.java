package br.com.rriosp.portfolio.agendamento.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO de saida contendo os dados processados e seguros de um agendamento confirmado.
 * Garante o encapsulamento da entidade JPA, evitando o vazamento de metadados internos e senhas.
 */
public record AgendamentoResponseDTO(
        UUID id,
        String nomePrestador,
        String nomeServico,
        String nomeCliente,
        String emailCliente,
        LocalDateTime dataHoraInicio,
        LocalDateTime dataHoraFim,
        String status
) {
}