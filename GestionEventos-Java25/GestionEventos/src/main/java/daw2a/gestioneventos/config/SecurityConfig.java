package daw2a.gestioneventos.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import static org.springframework.http.HttpMethod.DELETE;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.OPTIONS;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.http.HttpMethod.PUT;

import java.util.List;
import java.util.Set;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
                                           JwtAuthenticationFilter jwtFilter,
                                           RestAuthenticationEntryPoint authenticationEntryPoint,
                                           RestAccessDeniedHandler accessDeniedHandler) throws Exception {
        http
                // CORS: se enlaza el bean CorsConfigurationSource definido más abajo
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                )
                .authorizeHttpRequests(auth -> auth
                        // Rutas públicas de autenticación
                        .requestMatchers("/auth/login", "/auth/register", "/auth/logout").permitAll()
                        // Preflight CORS (OPTIONS) sin autenticación en cualquier ruta
                        .requestMatchers(OPTIONS, "/**").permitAll()
                        // Consultas: accesibles a cualquier usuario autenticado
                        .requestMatchers(GET, "/eventos", "/eventos/**").authenticated()
                        .requestMatchers(GET, "/organizadores", "/organizadores/**").authenticated()
                        .requestMatchers(GET, "/participantes", "/participantes/**").authenticated()
                        // Escritura / borrado: solo ORGANIZADOR
                        .requestMatchers(POST, "/eventos", "/eventos/**").hasRole("ORGANIZADOR")
                        .requestMatchers(PUT, "/eventos", "/eventos/**").hasRole("ORGANIZADOR")
                        .requestMatchers(DELETE, "/eventos", "/eventos/**").hasRole("ORGANIZADOR")
                        .requestMatchers(POST, "/organizadores", "/organizadores/**").hasRole("ORGANIZADOR")
                        .requestMatchers(PUT, "/organizadores", "/organizadores/**").hasRole("ORGANIZADOR")
                        .requestMatchers(DELETE, "/organizadores", "/organizadores/**").hasRole("ORGANIZADOR")
                        .requestMatchers(POST, "/participantes", "/participantes/**").hasRole("ORGANIZADOR")
                        .requestMatchers(PUT, "/participantes", "/participantes/**").hasRole("ORGANIZADOR")
                        .requestMatchers(DELETE, "/participantes", "/participantes/**").hasRole("ORGANIZADOR")
                        // El resto requiere autenticación
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:4200"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setAllowCredentials(true);
        // Expone cabeceras si el cliente Angular necesita leerlas
        config.setExposedHeaders(List.of("Authorization"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public Set<String> revokedTokens() {
        return java.util.Collections.synchronizedSet(new java.util.HashSet<>());
    }
}
