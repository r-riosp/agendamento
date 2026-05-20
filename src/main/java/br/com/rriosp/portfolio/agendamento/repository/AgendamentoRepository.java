package br.com.rriosp.portfolio.agendamento.repository;

import br.com.rriosp.portfolio.agendamento.model.Agendamento;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Interface de acesso a dados para a entidade Agendamento.
 * Contem as consultas criticas de intersecao de tempo e aplicacao de travas de concorrencia.
 */
public interface AgendamentoRepository extends JpaRepository<Agendamento, UUID> {

    /**
     * Busca agendamentos de um prestador que entram em conflito com o intervalo de tempo solicitado.
     * Este metodo nao aplica travas no banco e e ideal para renderizacao de grade livre (leitura).
     *
     * @param prestadorId Identificador do prestador.
     * @param inicio      Data e hora de inicio desejada.
     * @param fim         Data e hora de termino calculada.
     *
     * @return Lista de agendamentos que interceptam o periodo.
     */
    @Query("SELECT a FROM Agendamento a WHERE a.prestador.id = :prestadorId " +
            "AND ((a.dataHoraInicio < :fim AND a.dataHoraFim > :inicio)) " +
            "AND a.status != 'CANCELADO'")
    List<Agendamento> buscarAgendamentosPorPeriodo(
            @Param("prestadorId") Long prestadorId,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim
    );

    /**
     * Busca agendamentos conflitantes aplicando uma trava pessimista de escrita diretamente na linha do banco.
     * Utilizado exclusivamente no momento da transacao de confirmacao para mitigar overbooking sob altissima concorrencia.
     *
     * @param prestadorId Identificador do prestador.
     * @param inicio      Data e hora de inicio desejada.
     * @param fim         Data e hora de termino calculada.
     *
     * @return Lista de agendamentos que interceptam o periodo.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Agendamento a WHERE a.prestador.id = :prestadorId " +
            "AND ((a.dataHoraInicio < :fim AND a.dataHoraFim > :inicio)) " +
            "AND a.status != 'CANCELADO'")
    List<Agendamento> buscarAgendamentosConflitantesComLock(
            @Param("prestadorId") Long prestadorId,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim
    );
}