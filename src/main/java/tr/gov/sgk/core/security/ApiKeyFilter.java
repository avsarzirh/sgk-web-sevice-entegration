package tr.gov.sgk.core.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class ApiKeyFilter extends OncePerRequestFilter {

    @Value("${sgk.api.key}")
    private String apiKey;

    private static final String HEADER_NAME = "X-API-KEY";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // Swagger ve Ana sayfa için güvenlik kontrolü yapma (SecurityConfig'de de ayarlanacak)
        String path = request.getRequestURI();
        if (!path.startsWith("/api/")) {
            filterChain.doFilter(request, response);
            return;
        }

        String requestKey = request.getHeader(HEADER_NAME);
        if (requestKey != null) {
            try {
                requestKey = java.net.URLDecoder.decode(requestKey, "UTF-8");
            } catch (Exception e) {
                // Hata yoksayılabilir, orijinal header kullanılmaya devam eder
            }
        }

        if (apiKey.equals(requestKey)) {
            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                    "API_USER", null, Collections.emptyList());
            SecurityContextHolder.getContext().setAuthentication(auth);
            filterChain.doFilter(request, response);
        } else {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"sonucMesaj\": \"Geçersiz API Anahtarı. Lütfen ayarlar sayfasından doğru 'X-API-KEY' bilgisini girin.\"}");
        }
    }
}
