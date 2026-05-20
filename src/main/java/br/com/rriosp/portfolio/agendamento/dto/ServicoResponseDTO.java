package br.com.rriosp.portfolio.agendamento.dto;

import java.math.BigDecimal;

public record ServicoResponseDTO(
        String nomeServico,
        String nomePrestador,
        String emailPrestador,
        Integer duracaoMinutos,
        BigDecimal preco) {
}