package com.hclhostel.day30;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.JWK;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.OctetSequenceKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;

@SpringBootApplication
@Import({
        Day30Application.SecurityConfig.class,
        Day30Application.JwtService.class,
        Day30Application.AuthController.class,
        Day30Application.ApiController.class
})
public class Day30Application {

    public static void main(String[] args) {
        SpringApplication.run(Day30Application.class, args);
    }

    @Configuration
    static class SecurityConfig {

        @Bean
        PasswordEncoder passwordEncoder() {
            return new BCryptPasswordEncoder();
        }

        @Bean
        UserDetailsService userDetailsService(PasswordEncoder encoder) {
            UserDetails admin = User.withUsername("admin")
                    .password(encoder.encode("admin123"))
                    .roles("ADMIN")
                    .build();
            UserDetails student = User.withUsername("student")
                    .password(encoder.encode("student123"))
                    .roles("STUDENT")
                    .build();
            return new InMemoryUserDetailsManager(admin, student);
        }

        @Bean
        AuthenticationManager authenticationManager(
                UserDetailsService users,
                PasswordEncoder encoder) {
            DaoAuthenticationProvider provider =
                    new DaoAuthenticationProvider(encoder);
            provider.setUserDetailsService(users);
            return new ProviderManager(provider);
        }

        @Bean
        JwtEncoder jwtEncoder(@Value("${jwt.secret}") String secret) {
            SecretKey key = secretKey(secret);
            JWK jwk = new OctetSequenceKey.Builder(key)
                    .algorithm(JWSAlgorithm.HS256)
                    .keyID("day30-key")
                    .build();
            JWKSource<SecurityContext> source =
                    new ImmutableJWKSet<>(new JWKSet(jwk));
            return new NimbusJwtEncoder(source);
        }

        @Bean
        JwtDecoder jwtDecoder(@Value("${jwt.secret}") String secret) {
            return NimbusJwtDecoder.withSecretKey(secretKey(secret))
                    .macAlgorithm(MacAlgorithm.HS256)
                    .build();
        }

        @Bean
        JwtAuthenticationConverter jwtAuthenticationConverter() {
            JwtAuthenticationConverter converter =
                    new JwtAuthenticationConverter();
            converter.setJwtGrantedAuthoritiesConverter(jwt -> {
                String role = jwt.getClaimAsString("role");
                return List.of(new SimpleGrantedAuthority("ROLE_" + role));
            });
            return converter;
        }

        @Bean
        SecurityFilterChain securityFilterChain(
                HttpSecurity http,
                JwtDecoder decoder,
                JwtAuthenticationConverter converter) throws Exception {
            http
                    .csrf(csrf -> csrf.disable())
                    .sessionManagement(session ->
                            session.sessionCreationPolicy(
                                    SessionCreationPolicy.STATELESS))
                    .authorizeHttpRequests(auth -> auth
                            .requestMatchers(
                                    "/api/public",
                                    "/api/login",
                                    "/api/refresh").permitAll()
                            .requestMatchers("/api/admin").hasRole("ADMIN")
                            .requestMatchers("/api/student").hasRole("STUDENT")
                            .anyRequest().authenticated())
                    .oauth2ResourceServer(oauth -> oauth.jwt(jwt -> jwt
                            .decoder(decoder)
                            .jwtAuthenticationConverter(converter)));
            return http.build();
        }

        private SecretKey secretKey(String secret) {
            return new SecretKeySpec(
                    secret.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256");
        }
    }

    @Service
    static class JwtService {

        private final JwtEncoder encoder;
        private final Map<String, RefreshData> refreshTokens =
                new ConcurrentHashMap<>();

        JwtService(JwtEncoder encoder) {
            this.encoder = encoder;
        }

        String createAccessToken(String username, String role) {
            Instant now = Instant.now();
            JwtClaimsSet claims = JwtClaimsSet.builder()
                    .subject(username)
                    .issuedAt(now)
                    .expiresAt(now.plus(15, ChronoUnit.MINUTES))
                    .claim("role", role)
                    .build();
            JwsHeader header =
                    JwsHeader.with(MacAlgorithm.HS256).build();
            return encoder.encode(
                    JwtEncoderParameters.from(header, claims))
                    .getTokenValue();
        }

        String createRefreshToken(String username, String role) {
            String token = UUID.randomUUID().toString();
            refreshTokens.put(token, new RefreshData(username, role));
            return token;
        }

        RefreshData rotateRefreshToken(String oldToken) {
            RefreshData data = refreshTokens.remove(oldToken);
            if (data == null) {
                throw new IllegalArgumentException(
                        "Refresh token is invalid or already used.");
            }
            return data;
        }

        record RefreshData(String username, String role) {
        }
    }

    @RestController
    static class AuthController {

        private final AuthenticationManager authenticationManager;
        private final JwtService jwtService;

        AuthController(
                AuthenticationManager authenticationManager,
                JwtService jwtService) {
            this.authenticationManager = authenticationManager;
            this.jwtService = jwtService;
        }

        @PostMapping("/api/login")
        Map<String, String> login(@RequestBody LoginRequest request) {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.username(),
                            request.password()));
            String role = auth.getAuthorities().stream()
                    .findFirst()
                    .orElseThrow()
                    .getAuthority()
                    .replace("ROLE_", "");
            return tokens(auth.getName(), role);
        }

        @PostMapping("/api/refresh")
        Map<String, String> refresh(
                @RequestBody RefreshRequest request) {
            JwtService.RefreshData data =
                    jwtService.rotateRefreshToken(request.refreshToken());
            return tokens(data.username(), data.role());
        }

        private Map<String, String> tokens(String username, String role) {
            return Map.of(
                    "accessToken",
                    jwtService.createAccessToken(username, role),
                    "refreshToken",
                    jwtService.createRefreshToken(username, role));
        }

        record LoginRequest(String username, String password) {
        }

        record RefreshRequest(String refreshToken) {
        }
    }

    @RestController
    static class ApiController {

        @GetMapping("/api/public")
        Map<String, String> publicEndpoint() {
            return Map.of("message", "Public endpoint");
        }

        @GetMapping("/api/admin")
        Map<String, String> adminEndpoint() {
            return Map.of("message", "ADMIN endpoint");
        }

        @GetMapping("/api/student")
        Map<String, String> studentEndpoint() {
            return Map.of("message", "STUDENT endpoint");
        }
    }
}
