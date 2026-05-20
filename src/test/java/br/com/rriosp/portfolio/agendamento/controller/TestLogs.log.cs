ockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/rriosp/.m2/repository/net/bytebuddy/byte-buddy-agent/1.17.8/byte-buddy-agent-1.17.8.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
2026-05-18T22:04:10.256-03:00  WARN 57794 --- [           main] .s.a.UserDetailsServiceAutoConfiguration : 

Using generated security password: 0a444e2b-639f-4bed-ad22-d4f4a8b12ada

This generated password is for development use only. Your security configuration must be updated before running your application in production.

2026-05-18T22:04:10.333-03:00  INFO 57794 --- [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-05-18T22:04:10.334-03:00  INFO 57794 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-05-18T22:04:10.338-03:00  INFO 57794 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 3 ms
2026-05-18T22:04:10.426-03:00  INFO 57794 --- [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name inMemoryUserDetailsManager
2026-05-18T22:04:10.691-03:00  INFO 57794 --- [           main] b.c.r.p.a.c.AgendamentoControllerTest    : Started AgendamentoControllerTest in 3.109 seconds (process running for 5.271)

MockHttpServletRequest:
      HTTP Method = POST
      Request URI = /api/public/v1/agendamentos
       Parameters = {}
          Headers = [Content-Type:"application/json;charset=UTF-8", Content-Length:"148"]
             Body = {"prestadorId":1,"servicoId":1,"nomeCliente":"John Doe","emailCliente":"email-invalido-sem-arroba","dataHoraInicio":"2026-05-20T22:04:10.735390467"}
    Session Attrs = {org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository.CSRF_TOKEN=org.springframework.security.web.csrf.DefaultCsrfToken@614cbec4}

Handler:
             Type = null

Async:
    Async started = false
     Async result = null

Resolved Exception:
             Type = null

ModelAndView:
        View name = null
             View = null
            Model = null

FlashMap:
       Attributes = null

MockHttpServletResponse:
           Status = 403
    Error message = Forbidden
          Headers = [X-Content-Type-Options:"nosniff", X-XSS-Protection:"0", Cache-Control:"no-cache, no-store, max-age=0, must-revalidate", Pragma:"no-cache", Expires:"0", X-Frame-Options:"DENY"]
     Content type = null
             Body = 
    Forwarded URL = null
   Redirected URL = null
          Cookies = []

java.lang.AssertionError: Status expected:<400> but was:<403>
Expected :400
Actual   :403
<Click to see difference>


	at org.springframework.test.util.AssertionErrors.fail(AssertionErrors.java:62)
	at org.springframework.test.util.AssertionErrors.assertEquals(AssertionErrors.java:129)
	at org.springframework.test.web.servlet.result.StatusResultMatchers.lambda$matcher$0(StatusResultMatchers.java:600)
	at org.springframework.test.web.servlet.MockMvc$1.andExpect(MockMvc.java:212)
	at br.com.rriosp.portfolio.agendamento.controller.AgendamentoControllerTest.criarAgendamento_ComEmailInvalido_DeveRetornarBadRequest(AgendamentoControllerTest.java:81)


MockHttpServletRequest:
      HTTP Method = POST
      Request URI = /api/public/v1/agendamentos
       Parameters = {}
          Headers = [Content-Type:"application/json;charset=UTF-8", Content-Length:"137"]
             Body = {"prestadorId":1,"servicoId":1,"nomeCliente":"John Doe","emailCliente":"john@email.com","dataHoraInicio":"2026-05-20T22:04:10.886142402"}
    Session Attrs = {org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository.CSRF_TOKEN=org.springframework.security.web.csrf.DefaultCsrfToken@4a2653a0}

Handler:
             Type = null

Async:
    Async started = false
     Async result = null

Resolved Exception:
             Type = null

ModelAndView:
        View name = null
             View = null
            Model = null

FlashMap:
       Attributes = null

MockHttpServletResponse:
           Status = 403
    Error message = Forbidden
          Headers = [X-Content-Type-Options:"nosniff", X-XSS-Protection:"0", Cache-Control:"no-cache, no-store, max-age=0, must-revalidate", Pragma:"no-cache", Expires:"0", X-Frame-Options:"DENY"]
     Content type = null
             Body = 
    Forwarded URL = null
   Redirected URL = null
          Cookies = []

java.lang.AssertionError: Status expected:<201> but was:<403>
Expected :201
Actual   :403
<Click to see difference>


	at org.springframework.test.util.AssertionErrors.fail(AssertionErrors.java:62)
	at org.springframework.test.util.AssertionErrors.assertEquals(AssertionErrors.java:129)
	at org.springframework.test.web.servlet.result.StatusResultMatchers.lambda$matcher$0(StatusResultMatchers.java:600)
	at org.springframework.test.web.servlet.MockMvc$1.andExpect(MockMvc.java:212)
	at br.com.rriosp.portfolio.agendamento.controller.AgendamentoControllerTest.criarAgendamento_ComPayloadValido_DeveRetornarCreated(AgendamentoControllerTest.java:63)

