package br.com.rriosp.portfolio.agendamento.config;

import br.com.rriosp.portfolio.agendamento.model.ConfiguracaoHorario;
import br.com.rriosp.portfolio.agendamento.model.Prestador;
import br.com.rriosp.portfolio.agendamento.model.Servico;
import br.com.rriosp.portfolio.agendamento.repository.ConfiguracaoHorarioRepository;
import br.com.rriosp.portfolio.agendamento.repository.PrestadorRepository;
import br.com.rriosp.portfolio.agendamento.repository.ServicoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

/**
 * Classe de configuracao responsavel por popular o banco de dados com informacoes iniciais.
 * Facilita o desenvolvimento e testes em ambientes locais garantindo que a base nao esteja vazia.
 */
@Configuration
@Profile("!prod") // Evita que este script rode acidentalmente em producao
public class DataSeederConfig {

    private static final Logger LOGGER = LoggerFactory.getLogger(DataSeederConfig.class);

    /**
     * Executa o script de inicializacao de dados logo apos o contexto do Spring ser carregado.
     *
     * @param prestadorRepository           Repositorio de prestadores.
     * @param servicoRepository             Repositorio de servicos.
     * @param configuracaoHorarioRepository Repositorio de configuracoes de horario.
     *
     * @return O corredor de comandos que o Spring executara na inicializacao.
     */
    @Bean
    public CommandLineRunner inicializarDados(
            PrestadorRepository prestadorRepository,
            ServicoRepository servicoRepository,
            ConfiguracaoHorarioRepository configuracaoHorarioRepository
    ) {
        return args -> {
            LOGGER.info("Iniciando verificacao de Data Seeding...");

            if (prestadorRepository.count() == 0) {
                LOGGER.info("Banco de dados vazio. Populando dados iniciais...");

                Prestador prestador = Prestador.builder()
                        .nome("Rafael Rios")
                        .email("rafael@exemplo.com")
                        .senha("senha123") // No futuro, isso sera encriptado via BCrypt
                        .nomeSlug("rafael-rios")
                        .build();

                prestadorRepository.save(prestador);

                Servico servicoConsultoria = Servico.builder()
                        .prestador(prestador)
                        .nome("Consultoria Tech")
                        .duracaoMinutos(60)
                        .preco(new BigDecimal("150.00"))
                        .build();

                Servico servicoMentoria = Servico.builder()
                        .prestador(prestador)
                        .nome("Mentoria Code Review")
                        .duracaoMinutos(30)
                        .preco(new BigDecimal("80.00"))
                        .build();

                servicoRepository.saveAll(List.of(servicoConsultoria, servicoMentoria));

                ConfiguracaoHorario configSegunda = ConfiguracaoHorario.builder()
                        .prestador(prestador)
                        .diaSemana(DayOfWeek.MONDAY)
                        .horaInicio(LocalTime.of(9, 0))
                        .horaFim(LocalTime.of(18, 0))
                        .build();

                ConfiguracaoHorario configTerca = ConfiguracaoHorario.builder()
                        .prestador(prestador)
                        .diaSemana(DayOfWeek.TUESDAY)
                        .horaInicio(LocalTime.of(9, 0))
                        .horaFim(LocalTime.of(18, 0))
                        .build();

                configuracaoHorarioRepository.saveAll(List.of(configSegunda, configTerca));

                LOGGER.info("Data Seeding concluido com sucesso! Prestador ID: {}", prestador.getId());
            } else {
                LOGGER.info("Data Seeding ignorado: O banco de dados ja contem registros.");
            }
        };
    }
}