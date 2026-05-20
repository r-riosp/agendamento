package br.com.rriosp.portfolio.agendamento.repository;

import br.com.rriosp.portfolio.agendamento.model.Prestador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Interface de acesso a dados para a entidade Prestador.
 * Extende JpaRepository para prover as operacoes padrao de CRUD.
 */
public interface PrestadorRepository extends JpaRepository<Prestador, Long> {

    /**
     * Recupera um prestador com base no identificador amigavel (slug) utilizado na URL publica.
     *
     * @param nomeSlug Identificador unico da URL do prestador.
     *
     * @return Um Optional contendo o Prestador, se encontrado.
     */
    Optional<Prestador> findByNomeSlug(String nomeSlug);

    /**
     * Verifica a existencia de um prestador pelo endereco de e-mail.
     *
     * @param email Endereco de e-mail a ser verificado.
     *
     * @return Verdadeiro se o e-mail ja estiver registrado.
     */
    boolean existsByEmail(String email);
}