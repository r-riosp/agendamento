package br.com.rriosp.portfolio.agendamento.service;

import br.com.rriosp.portfolio.agendamento.dto.ServicoResponseDTO;
import br.com.rriosp.portfolio.agendamento.model.Servico;
import br.com.rriosp.portfolio.agendamento.repository.ServicoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Servico responsavel pelo gerenciamento e visualizacao do catalogo de servicos.
 * Isola as regras de negocio de servicos, respeitando o Principio da Responsabilidade Unica (SRP).
 */
@Service
@RequiredArgsConstructor
public class ServicoService {

    private final ServicoRepository servicoRepository;

    /**
     * Busca um servico especifico pelo seu identificador unico e mapeia para o DTO de saida.
     *
     * @param servicoId Identificador unico do servico no banco de dados.
     * @return DTO contendo os dados publicos do servico e as informacoes do prestador vinculado.
     * @throws IllegalArgumentException caso o ID fornecido nao exista na base de dados.
     */
    @Transactional(readOnly = true)
    public ServicoResponseDTO visualizarServico(Long servicoId) {
        Servico servico = servicoRepository.findById(servicoId)
                .orElseThrow(() -> new IllegalArgumentException("Servico nao encontrado na base de dados."));

        return new ServicoResponseDTO(
                servico.getNome(),
                servico.getPrestador().getNome(),
                servico.getPrestador().getEmail(),
                servico.getDuracaoMinutos(),
                servico.getPreco()
        );
    }

    @Transactional
    public List<ServicoResponseDTO> listarServicosPrestador(Long prestadorId) {
         List<Servico> servico = servicoRepository.findAllByPrestadorId(prestadorId);

        return servico.stream().map(this::converterParaResponseDTO).toList();
    }

    public ServicoResponseDTO converterParaResponseDTO(Servico servico) {
        return new ServicoResponseDTO(
                servico.getNome(),
                servico.getPrestador().getNome(),
                servico.getPrestador().getEmail(),
                servico.getDuracaoMinutos(),
                servico.getPreco()
        );
    }
}