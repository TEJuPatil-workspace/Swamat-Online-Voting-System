
package com.example.Swamat_Online_Voting_System;

import com.example.Swamat_Online_Voting_System.config.CustomWebAuthenticationDetails;
import com.example.Swamat_Online_Voting_System.config.RoleBasedAuthenticationProvider;
import com.example.Swamat_Online_Voting_System.config.RoleBasedAuthenticationSuccessHandler;
import com.example.Swamat_Online_Voting_System.service.CustomUserDetailsService;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.authentication.AuthenticationDetailsSource;

@Configuration
public class SecurityConfig {

    private final RoleBasedAuthenticationProvider authenticationProvider;
    private final RoleBasedAuthenticationSuccessHandler successHandler;
    private final CustomUserDetailsService userDetailsService;
    private final String rememberMeKey;

    public SecurityConfig(
            RoleBasedAuthenticationProvider authenticationProvider,
            RoleBasedAuthenticationSuccessHandler successHandler,
            CustomUserDetailsService userDetailsService,
            @Value("${swamat.security.remember-me-key}") String rememberMeKey) {

        this.authenticationProvider = authenticationProvider;
        this.successHandler = successHandler;
        this.userDetailsService = userDetailsService;
        this.rememberMeKey = rememberMeKey;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .authenticationProvider(authenticationProvider)

            .authorizeHttpRequests(auth -> auth

                .requestMatchers(
                    "/",
                    "/login",
                    "/register",
                    "/registration-success",
                    "/css/**",
                    "/js/**",
                    "/images/**",
                    "/uploads/candidates/**",
                    "/uploads/parties/**",
                    "/error"
                ).permitAll()

                .requestMatchers("/voter/**").hasRole("VOTER")
                .requestMatchers("/candidate/**").hasRole("CANDIDATE")
                .requestMatchers("/admin/**").hasRole("ADMIN")

                .anyRequest().authenticated()
            )

            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("email")
                .passwordParameter("password")

                .authenticationDetailsSource(
                    (AuthenticationDetailsSource<HttpServletRequest,
                            CustomWebAuthenticationDetails>)
                            CustomWebAuthenticationDetails::new
                )

                .successHandler(successHandler)
                .failureUrl("/login?error=true")
                .permitAll()
            )

            // Remember Me - 7 Days
            .rememberMe(remember -> remember
                .key(rememberMeKey)
                .tokenValiditySeconds(604800)
                .rememberMeParameter("remember-me")
                .userDetailsService(userDetailsService)
            )

            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .permitAll()
            );

        return http.build();
    }
}
