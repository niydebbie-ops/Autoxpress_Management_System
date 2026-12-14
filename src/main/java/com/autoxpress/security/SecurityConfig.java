
package com.autoxpress.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

@Configuration
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .userDetailsService(userDetailsService)

                .csrf(csrf -> csrf
                        .csrfTokenRepository(
                                CookieCsrfTokenRepository.withHttpOnlyFalse()
                        )
                        .csrfTokenRequestHandler(
                                new CsrfTokenRequestAttributeHandler()
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        // Public resources
                        .requestMatchers(
                                "/login.html",
                                "/csrf",
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/favicon.ico"
                        ).permitAll()

                        // Only Admin can open User Management page
                        .requestMatchers("/users.html")
                        .hasRole("ADMIN")

                        // Only Admin can manage user accounts
                        .requestMatchers("/api/users/**")
                        .hasRole("ADMIN")

                        // Reports contain all system summaries and are Admin-only.
                        .requestMatchers("/api/reports/**")
                        .hasRole("ADMIN")
                        // Enforce the same create/update/delete permissions as
                        // the dashboard.  Hiding a button is only a usability
                        // feature; these rules protect the API as well.
                        .requestMatchers(HttpMethod.PUT, "/api/products/**", "/api/customers/**", "/api/suppliers/**")
                        .hasRole("MANAGER")
                        .requestMatchers(HttpMethod.DELETE, "/api/products/**", "/api/customers/**", "/api/suppliers/**")
                        .denyAll()
                        .requestMatchers(HttpMethod.PATCH,
                                "/api/products/*/archive", "/api/customers/*/archive", "/api/suppliers/*/archive",
                                "/api/sales/*/archive", "/api/clinic-services/*/archive",
                                "/api/import-batches/*/archive", "/api/import-items/*/archive")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/customers/**")
                        .hasAnyRole("MANAGER", "SALESPERSON")

                        .requestMatchers(HttpMethod.POST, "/api/suppliers/**", "/api/import-batches/**", "/api/import-items/**")
                        .hasRole("MANAGER")

                        .requestMatchers("/api/suppliers/**", "/api/import-batches/**", "/api/import-items/**")
                        .hasAnyRole("ADMIN", "MANAGER")

                        // Managers own routine inventory maintenance.
                        .requestMatchers(HttpMethod.POST, "/api/products/**")
                        .hasRole("MANAGER")

                        // Salespeople can record sales; management can also record them.
                        .requestMatchers(HttpMethod.POST, "/api/sales/**")
                        .hasAnyRole("MANAGER", "SALESPERSON")
                        .requestMatchers(HttpMethod.PUT, "/api/sales/**")
                        .hasRole("MANAGER")
                        .requestMatchers(HttpMethod.PUT, "/api/clinic-services/**")
                        .hasRole("MANAGER")
                        .requestMatchers(HttpMethod.PUT, "/api/import-batches/**", "/api/import-items/**")
                        .hasRole("MANAGER")
                        .requestMatchers(HttpMethod.POST, "/api/clinic-services/**")
                        .hasRole("MANAGER")

                        // Authenticated users can access account endpoints
                        .requestMatchers("/api/account/**")
                        .authenticated()

                        // Other API endpoints require login
                        .requestMatchers("/api/**")
                        .authenticated()

                        // All other pages require login
                        .anyRequest()
                        .authenticated()
                )

                .formLogin(form -> form
                        .loginPage("/login.html")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/login.html?error=true")
                        .permitAll()
                )

                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login.html?logout=true")
                        .permitAll()
                );

        return http.build();
    }
}
