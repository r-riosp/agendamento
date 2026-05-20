package br.com.rriosp.portfolio.agendamento.controller;

import br.com.rriosp.portfolio.agendamento.dto.ServicoResponseDTO;
import br.com.rriosp.portfolio.agendamento.repository.ServicoRepository;
import br.com.rriosp.portfolio.agendamento.service.ServicoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/public/v1/prestadores")
@RequiredArgsConstructor
public class PrestadorController {

    private final ServicoRepository servicoRepository;
    private final ServicoService servicoService;

    @GetMapping("/{id}/servicos")
    public ResponseEntity<List<ServicoResponseDTO>> listarServicosPrestador(@PathVariable Long id) {
        List<ServicoResponseDTO> response = servicoService.listarServicosPrestador(id);

        return ResponseEntity.ok(response);
    }
}
