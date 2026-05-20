package br.com.rriosp.portfolio.agendamento.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO de entrada para a criacao de um novo agendamento.
 * Utiliza o conceito de Record do Java 17 para garantir imutabilidade e thread-safety.
 * Implementa validacoes rigorosas na borda da API para mitigar injecao de dados invalidos.
 */
public record AgendamentoRequestDTO(

        @NotNull(message = "O ID do prestador e obrigatorio.")
        Long prestadorId,

        Long servicoId,

        @NotBlank(message = "O nome do cliente e obrigatorio.")
        @Size(max = 100, message = "O nome deve ter no maximo 100 caracteres.")
        String nomeCliente,

        @NotBlank(message = "O e-mail do cliente e obrigatorio.")
        @Email(message = "O formato do e-mail e invalido.")
        @Size(max = 150, message = "O e-mail deve ter no maximo 150 caracteres.")
        String emailCliente,

        @NotNull(message = "A data e hora de inicio sao obrigatorias.")
        @FutureOrPresent(message = "A data e hora do agendamento devem ser no presente ou no futuro.")
        LocalDateTime dataHoraInicio
) {}