package br.com.rriosp.portfolio.agendamento.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Classe central de configuracao de seguranca da aplicacao.
 * Define o isolamento das rotas publicas e a protecao das rotas administrativas,
 * alem de adequar o framework para o padrao de API REST Stateless.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Constroi a cadeia de filtros de seguranca (Security Filter Chain).
     *
     * @param http Objeto HttpSecurity para injecao das configuracoes.
     *
     * @return A cadeia de filtros construida.
     *
     * @throws Exception Caso ocorra falha na definicao das regras.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                // Desabilita a protecao CSRF (Cross-Site Request Forgery) pois a API e stateless e nao utiliza cookies de sessao
                .csrf(AbstractHttpConfigurer::disable)

                // Define a politica de sessao como STATELESS, otimizando o consumo de memoria do servidor
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Mapeamento das regras de autorizacao por rotas
                .authorizeHttpRequests(auth -> auth
                        // Libera totalmente os endpoints publicos de agendamento (Etapas do cliente final)
                        .requestMatchers("/api/public/**").permitAll()

                        // Qualquer outra rota (ex: /api/dashboard) exigira um token de autenticacao valido
                        .anyRequest().authenticated()
                )
                .build();
    }
}