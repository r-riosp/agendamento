package br.com.rriosp.portfolio.agendamento.repository;

import br.com.rriosp.portfolio.agendamento.model.ConfiguracaoHorario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.DayOfWeek;
import java.util.Optional;
import java.util.UUID;

/**
 * Interface de acesso a dados para a entidade ConfiguracaoHorario.
 */
public interface ConfiguracaoHorarioRepository extends JpaRepository<ConfiguracaoHorario, UUID> {

    /**
     * Busca a configuracao de grade de horario de um prestador para um dia especifico da semana.
     *
     * @param prestadorId Identificador unico do prestador.
     * @param diaSemana   Dia da semana (ex: MONDAY, TUESDAY).
     *
     * @return Um Optional contendo a configuracao de horario daquele dia, se definida.
     */
    Optional<ConfiguracaoHorario> findByPrestadorIdAndDiaSemana(Long prestadorId, DayOfWeek diaSemana);
}