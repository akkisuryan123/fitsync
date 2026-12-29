
package com.fitsync.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                "/api/organizations",
                                "/api/users/register",
                                "/api/auth/register-organization"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/gyms/organization/**",
                                "/api/gyms/*/logo"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/gyms/organization/**",
                                "/api/gyms/*/organization/*"
                        ).permitAll()
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/gyms/*/organization/*",
                                "/api/membership-plans/*/gym/*"
                        ).permitAll()
                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/gyms/*/organization/*/deactivate"
                        ).permitAll()
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/membership-plans/gym/**"
                        ).permitAll()
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/membership-plans/gym/**",
                                "/api/membership-plans/*/gym/*"
                        ).permitAll()
                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/membership-plans/*/gym/*/deactivate"
                        ).permitAll()
                        .requestMatchers(HttpMethod.POST,
                                "/api/members/organization/**"
                        ).permitAll()
                        .requestMatchers(HttpMethod.GET,
                                "/api/members/organization/**",
                                "/api/members/*/organization/*").permitAll()
                        .requestMatchers(HttpMethod.PUT,
                                "/api/members/*/organization/*").permitAll()

                        .requestMatchers(HttpMethod.PATCH,
                                "/api/members/*/organization/*/deactivate").permitAll()
                        .requestMatchers(HttpMethod.POST,
                                "/api/memberships").permitAll()

                        .requestMatchers(HttpMethod.GET,
                                "/api/memberships/**").permitAll()
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/payments/cash"
                        ).permitAll()
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/payments/**"
                        ).permitAll()

                        .anyRequest().authenticated()
                );

        return http.build();
    }
}
