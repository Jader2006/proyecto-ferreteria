package com.tornillofeliz.inventario.security;

import com.tornillofeliz.inventario.controller.ApiRoutes;
import com.tornillofeliz.inventario.repository.UsuarioRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String ADMIN = "ADMIN";
    private static final String COMPRAS = "COMPRAS";
    private static final String VENDEDOR = "VENDEDOR";
    private static final String CONTADOR = "CONTADOR";

    private final UsuarioRepository usuarioRepository;

    public SecurityConfig(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   JwtAuthenticationFilter jwtAuthenticationFilter) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/index.html", "/login.html", "/style.css", "/script.js", "/favicon.ico", "/assets/**").permitAll()
                        .requestMatchers(HttpMethod.POST, ApiRoutes.AUTH + "/login").permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html", "/actuator/health").permitAll()
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(HttpMethod.POST, ApiRoutes.AUTH + "/register").hasRole(ADMIN)
                        .requestMatchers(ApiRoutes.USUARIOS + "/**").hasRole(ADMIN)
                        .requestMatchers(ApiRoutes.USUARIOS).hasRole(ADMIN)
                        .requestMatchers(HttpMethod.GET, ApiRoutes.DASHBOARD + "/**").hasAnyRole(ADMIN, CONTADOR)
                        .requestMatchers(HttpMethod.GET, ApiRoutes.REPORTES + "/**").hasAnyRole(ADMIN, CONTADOR)
                        .requestMatchers(HttpMethod.GET, ApiRoutes.MOVIMIENTOS + "/**").hasAnyRole(ADMIN, CONTADOR)
                        .requestMatchers(HttpMethod.GET, ApiRoutes.MOVIMIENTOS).hasAnyRole(ADMIN, CONTADOR)
                        .requestMatchers(ApiRoutes.ALERTAS + "/**").hasAnyRole(ADMIN, COMPRAS)
                        .requestMatchers(ApiRoutes.ALERTAS).hasAnyRole(ADMIN, COMPRAS)
                        .requestMatchers(HttpMethod.POST, ApiRoutes.COMPRAS + "/**").hasAnyRole(ADMIN, COMPRAS)
                        .requestMatchers(HttpMethod.POST, ApiRoutes.COMPRAS).hasAnyRole(ADMIN, COMPRAS)
                        .requestMatchers(HttpMethod.POST, ApiRoutes.VENTAS + "/**").hasAnyRole(ADMIN, VENDEDOR)
                        .requestMatchers(HttpMethod.POST, ApiRoutes.VENTAS).hasAnyRole(ADMIN, VENDEDOR)
                        .requestMatchers(ApiRoutes.PRODUCTO_PROVEEDORES + "/**").hasAnyRole(ADMIN, COMPRAS)
                        .requestMatchers(ApiRoutes.PRODUCTO_PROVEEDORES).hasAnyRole(ADMIN, COMPRAS)
                        .requestMatchers(HttpMethod.GET, ApiRoutes.PRODUCTOS + "/stock-bajo").hasAnyRole(ADMIN, COMPRAS)
                        .requestMatchers(HttpMethod.GET, ApiRoutes.PRODUCTOS + "/**").hasAnyRole(ADMIN, COMPRAS, VENDEDOR, CONTADOR)
                        .requestMatchers(HttpMethod.GET, ApiRoutes.PRODUCTOS).hasAnyRole(ADMIN, COMPRAS, VENDEDOR, CONTADOR)
                        .requestMatchers(HttpMethod.POST, ApiRoutes.PRODUCTOS).hasRole(ADMIN)
                        .requestMatchers(HttpMethod.POST, ApiRoutes.PRODUCTOS + "/**").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.PUT, ApiRoutes.PRODUCTOS + "/**").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.DELETE, ApiRoutes.PRODUCTOS + "/**").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.DELETE, ApiRoutes.PROVEEDORES + "/**").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.POST, ApiRoutes.PROVEEDORES).hasAnyRole(ADMIN, COMPRAS)
                        .requestMatchers(HttpMethod.PUT, ApiRoutes.PROVEEDORES + "/**").hasAnyRole(ADMIN, COMPRAS)
                        .requestMatchers(ApiRoutes.PROVEEDORES + "/**").hasAnyRole(ADMIN, COMPRAS)
                        .requestMatchers(ApiRoutes.PROVEEDORES).hasAnyRole(ADMIN, COMPRAS)
                        .anyRequest().authenticated()
                )
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return username -> usuarioRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService());
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
