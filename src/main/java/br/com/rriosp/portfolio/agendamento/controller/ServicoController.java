package br.com.rriosp.portfolio.agendamento.controller;

import br.com.rriosp.portfolio.agendamento.dto.ServicoResponseDTO;
import br.com.rriosp.portfolio.agendamento.service.ServicoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST para exibicao publica do catalogo de servicos.
 * Permite que o Front-end consulte as informacoes de preco e duracao antes do agendamento.
 */
@RestController
@RequestMapping("/api/public/v1/servicos")
@RequiredArgsConstructor
public class ServicoController {

    private final ServicoService servicoService;

    /**
     * Endpoint para buscar os detalhes de um servico especifico.
     * Utiliza o verbo HTTP GET, mapeando o ID diretamente na URL (Path Variable).
     *
     * @param id Identificador do servico repassado pela URL.
     * @return DTO contendo as informacoes detalhadas do servico com status 200 OK.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ServicoResponseDTO> buscarServicoPorId(@PathVariable Long id) {
        ServicoResponseDTO response = servicoService.visualizarServico(id);
        return ResponseEntity.ok(response);
    }
}