package com.example.demo.rateLimiting;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// Interceptor que roda ANTES do controller (no preHandle) e decide se a
// requisição pode passar ou se já bateu no limite de requisições permitido.
@Component
public class RateLimitingInterceptor implements HandlerInterceptor {

    // Guardamos um "balde" (Bucket) de tokens para cada IP que chamar o endpoint.
    // Assim, o limite é por cliente: um IP que gastar todas as tentativas dele
    // não afeta os outros IPs, que continuam com o balde cheio.
    // Um mapa para cada endpoint, porque cada um tem um limite diferente.
    private final Map<String, Bucket> bucketsPorIpCriarAdmin = new ConcurrentHashMap<>();
    private final Map<String, Bucket> bucketsPorIpListarAdmin = new ConcurrentHashMap<>();
    private final Map<String, Bucket> bucketsPorIpLogin = new ConcurrentHashMap<>();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String metodoHttp = request.getMethod();
        // getServletPath devolve o caminho já decodificado. Exemplo: /auth/%6Cogin vira /auth/login,
        // então ninguém escapa do limite escrevendo a rota de outro jeito
        String caminho = request.getServletPath();
        String ipDoCliente = request.getRemoteAddr();

        boolean ehRotaDeCriarAdmin = metodoHttp.equals("POST") && caminho.equals("/admin/criar");
        boolean ehRotaDeListarAdmin = metodoHttp.equals("GET") && caminho.equals("/admin");
        boolean ehRotaDeLogin = metodoHttp.equals("POST") && caminho.equals("/auth/login");

        Bucket bucketDoCliente;

        if (ehRotaDeCriarAdmin) {
            // computeIfAbsent: se esse IP ainda não tem um balde, cria um novo.
            // Se já tem, reaproveita o mesmo balde (com os tokens que sobraram).
            bucketDoCliente = bucketsPorIpCriarAdmin.computeIfAbsent(ipDoCliente, ip -> criarBucketParaCriarAdmin());
        } else if (ehRotaDeListarAdmin) {
            bucketDoCliente = bucketsPorIpListarAdmin.computeIfAbsent(ipDoCliente, ip -> criarBucketParaListarAdmin());
        } else if (ehRotaDeLogin) {
            bucketDoCliente = bucketsPorIpLogin.computeIfAbsent(ipDoCliente, ip -> criarBucketParaLogin());
        } else {
            // Qualquer outra rota não tem rate limiting, deixa passar direto.
            return true;
        }

        // Tenta consumir 1 token do balde. Se não sobrar token, a requisição é bloqueada.
        boolean tinhaTokenDisponivel = bucketDoCliente.tryConsume(1);

        if (!tinhaTokenDisponivel) {
            // O erro interrompe aqui, e o controller nunca é chamado.
            // TOO_MANY_REQUESTS é o status 429
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Muitas requisições. Aguarde um pouco e tente novamente.");
        }

        return true; // true = segue o fluxo normal, chama o controller
    }

    // Limite da criação de admin: 5 requisições por minuto, por IP.
    // É um endpoint "sensível" (cria dados), por isso o limite é mais apertado.
    private Bucket criarBucketParaCriarAdmin() {
        Refill refil = Refill.greedy(5, Duration.ofMinutes(1));
        Bandwidth limite = Bandwidth.classic(5, refil);
        return Bucket.builder().addLimit(limite).build();
    }

    // Limite do login: 5 tentativas por minuto, por IP.
    // Atrapalha quem tenta adivinhar a senha de alguém testando várias.
    private Bucket criarBucketParaLogin() {
        Refill refil = Refill.greedy(5, Duration.ofMinutes(1));
        Bandwidth limite = Bandwidth.classic(5, refil);
        return Bucket.builder().addLimit(limite).build();
    }

    // Limite da listagem de admins: 20 requisições por minuto, por IP.
    // É só leitura, por isso pode ser mais permissivo que o de criação.
    private Bucket criarBucketParaListarAdmin() {
        Refill refil = Refill.greedy(20, Duration.ofMinutes(1));
        Bandwidth limite = Bandwidth.classic(20, refil);
        return Bucket.builder().addLimit(limite).build();
    }

}