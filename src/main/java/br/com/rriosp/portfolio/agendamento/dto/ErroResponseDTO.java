package br.com.rriosp.portfolio.agendamento.dto;

import java.time.LocalDateTime;

/**
 * Record padronizado para respostas de erro da API.
 * Garante que o Front-end receba sempre um contrato consistente, independente da falha.
 */
public record ErroResponseDTO(
        LocalDateTime timestamp,
        int status,
        String erro,
        String mensagem
) {}