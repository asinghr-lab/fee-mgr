package com.discover.schoolfee.identity.infrastructure;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .authorizeHttpRequests(auth -> auth

                .requestMatchers(
                        "/css/**",
                        "/js/**",
                        "/images/**",
                        "/login",
                        "/h2-console/**")
                    .permitAll()

                .requestMatchers("/api/identity/auth/**")
                    .authenticated()

                .requestMatchers(
                        "/ui/identity/users/**",
                        "/api/identity/users/**")
                    .hasRole("ADMIN")

                .requestMatchers(
                        "/ui/identity/profile/**",
                        "/api/identity/profile/**")
                    .authenticated()

                .requestMatchers(
                        "/ui/school/**",
                        "/api/school/**")
                    .hasAnyRole("ADMIN", "STAFF")

                .requestMatchers(
                        "/ui/dashboard/admin/**")
                    .hasRole("ADMIN")

                .requestMatchers(
                        "/ui/dashboard/staff/**")
                    .hasAnyRole("ADMIN", "STAFF")

                .anyRequest()
                    .authenticated()
            )

            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl(
                        "/ui/dashboard",
                        true)
                .permitAll()
            )

            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )

            .httpBasic(basic -> {});

        /*
         * H2 console uses frames.
         */
        http.headers(headers ->
                headers.frameOptions(frame ->
                        frame.sameOrigin()));

        /*
         * For local development.
         *
         * Production should use a stricter CSRF strategy.
         */
        http.csrf(csrf ->
                csrf.ignoringRequestMatchers(
                        "/h2-console/**",
                        "/api/**"));

        return http.build();
    }
}