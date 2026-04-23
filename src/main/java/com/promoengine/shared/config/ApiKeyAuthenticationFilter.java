package com.promoengine.shared.config;

import com.promoengine.audit.domain.ApiClient;
import com.promoengine.audit.repository.ApiClientRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {

    private final ApiClientRepository apiClientRepository;
    private static final String API_KEY_HEADER = "X-API-Key";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // Hanya memvalidasi endpoint yang mengarah ke pengecekan keranjang oleh POS
        if (!request.getRequestURI().startsWith("/api/v1/promotions/check")) {
            filterChain.doFilter(request, response);
            return;
        }

        String apiKey = request.getHeader(API_KEY_HEADER);

        if (apiKey == null || apiKey.isBlank()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\": \"Missing X-API-Key header\"}");
            return;
        }

        Optional<ApiClient> clientOpt = apiClientRepository.findByApiKeyAndIsActiveTrue(apiKey);

        if (clientOpt.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\": \"Invalid or inactive API Key\"}");
            return;
        }

        ApiClient client = clientOpt.get();

        // Save Client ID into context so it can be extracted by Controller/Audit
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(client.getId(), apiKey, Collections.emptyList());
        
        SecurityContextHolder.getContext().setAuthentication(authentication);

        filterChain.doFilter(request, response);
    }
}
