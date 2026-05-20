package br.com.rriosp.portfolio.agendamento.repository;

import br.com.rriosp.portfolio.agendamento.model.Servico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Interface de acesso a dados para a entidade Servico.
 */
public interface ServicoRepository extends JpaRepository<Servico, Long> {

    /**
     * Busca todos os servicos cadastrados e vinculados a um determinado prestador.
     *
     * @param prestadorId Identificador unico do prestador.
     * @return Lista de servicos ativos do profissional.
     */
    List<Servico> findAllByPrestadorId(Long prestadorId);
}