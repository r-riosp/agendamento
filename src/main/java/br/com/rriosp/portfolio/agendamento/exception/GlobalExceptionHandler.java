package br.com.rriosp.portfolio.agendamento.exception;

import br.com.rriosp.portfolio.agendamento.dto.ErroResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

/**
 * Interceptador global de excecoes da API.
 * Utiliza Pattern Matching do Java 21 para definir o status HTTP e a mensagem de forma concisa e limpa.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Trata excecoes mapeadas na camada de negocio, falhas de validacao de DTO e erros imprevistos.
     *
     * @param exception A excecao capturada no ciclo de vida da requisicao HTTP.
     *
     * @return ResponseEntity contendo o DTO de erro e o status HTTP correspondente.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponseDTO> handleExceptions(Exception exception) {

        ErroResponseDTO errorDetails = switch (exception) {

            case MethodArgumentNotValidException e -> {
                String mensagensDeErro = e.getBindingResult().getFieldErrors().stream()
                        .map(FieldError::getDefaultMessage)
                        .collect(Collectors.joining("; "));

                yield new ErroResponseDTO(
                        LocalDateTime.now(),
                        HttpStatus.BAD_REQUEST.value(),
                        HttpStatus.BAD_REQUEST.getReasonPhrase(),
                        mensagensDeErro
                );
            }

            case IllegalArgumentException e -> new ErroResponseDTO(
                    LocalDateTime.now(),
                    HttpStatus.BAD_REQUEST.value(),
                    HttpStatus.BAD_REQUEST.getReasonPhrase(),
                    e.getMessage()
            );

            case IllegalStateException e -> new ErroResponseDTO(
                    LocalDateTime.now(),
                    HttpStatus.CONFLICT.value(),
                    HttpStatus.CONFLICT.getReasonPhrase(),
                    e.getMessage()
            );

            default -> new ErroResponseDTO(
                    LocalDateTime.now(),
                    HttpStatus.INTERNAL_SERVER_ERROR.value(),
                    HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                    "Ocorreu um erro interno no servidor. Contate o suporte tecnico."
            );
        };

        return ResponseEntity.status(errorDetails.status()).body(errorDetails);
    }
}