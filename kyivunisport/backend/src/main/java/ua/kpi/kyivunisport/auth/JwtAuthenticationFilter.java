package ua.kpi.kyivunisport.auth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/** FR-01: читає Authorization: Bearer ..., перевіряє JWT і записує користувача та роль у SecurityContext. */
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final TokenService tokens;

    public JwtAuthenticationFilter(TokenService tokens) { this.tokens = tokens; }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            try {
                TokenClaims claims = tokens.parse(header.substring(7));
                var authentication = new UsernamePasswordAuthenticationToken(
                        claims.subject(), null, List.of(new SimpleGrantedAuthority("ROLE_" + claims.role().name())));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (RuntimeException e) {
                SecurityContextHolder.clearContext();   // недійсний токен: запит лишається анонімним
            }
        }
        chain.doFilter(request, response);
    }
}
