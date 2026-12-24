package br.com.agendavet.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;

/**
 * Sem autenticação, o navegador do próprio usuário é o caminho de ataque. Este filtro:
 * <ul>
 * <li>recusa nomes de host desconhecidos (DNS rebinding);</li>
 * <li>exige JSON nas escritas, o que obriga o navegador a fazer preflight e, sem CORS liberado,
 * bloqueia formulários e scripts de outros sites (CSRF).</li>
 * </ul>
 */
@Component
public class ProtecaoLocalFilter extends OncePerRequestFilter {

    private static final Set<String> LEITURAS = Set.of("GET", "HEAD", "OPTIONS");

    private final Set<String> hosts;

    public ProtecaoLocalFilter(@Value("${agendavet.hosts-permitidos}") Set<String> hosts) {
        this.hosts = hosts;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest pedido, HttpServletResponse resposta, FilterChain cadeia)
            throws ServletException, IOException {
        resposta.setHeader("X-Content-Type-Options", "nosniff");
        resposta.setHeader("X-Frame-Options", "DENY");
        if (!hosts.contains(pedido.getServerName())) {
            recusar(resposta, HttpServletResponse.SC_FORBIDDEN, "Host não permitido.");
            return;
        }
        if (pedido.getRequestURI().startsWith(pedido.getContextPath() + "/api/")) {
            resposta.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
            if (!LEITURAS.contains(pedido.getMethod()) && !ehJson(pedido.getContentType())) {
                recusar(resposta, HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE, "Envie Content-Type: application/json.");
                return;
            }
        }
        cadeia.doFilter(pedido, resposta);
    }

    private static boolean ehJson(String tipo) {
        return tipo != null && tipo.split(";")[0].strip().equalsIgnoreCase(MediaType.APPLICATION_JSON_VALUE);
    }

    private static void recusar(HttpServletResponse resposta, int status, String detalhe) throws IOException {
        resposta.setStatus(status);
        resposta.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        resposta.setCharacterEncoding("UTF-8");
        resposta.getWriter().write("{\"status\":" + status + ",\"detail\":\"" + detalhe + "\"}");
    }
}
