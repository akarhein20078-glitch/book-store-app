package org.meobook.bookstore.configs;

import lombok.AllArgsConstructor;
import org.meobook.bookstore.services.UserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@AllArgsConstructor
public class WebSecurity {
    private final UserService userService;
    private final CustomAuthenticationSuccessHandler customAuthenticationSuccessHandler;

    @Bean
    public UserDetailsService userDetailsService() {
        return userService;
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService());
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        return httpSecurity
                // CSRF is kept enabled by default (Spring Security). Thymeleaf th:action forms include the token automatically.
                .formLogin(httpForm -> httpForm
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .usernameParameter("email")
                        .passwordParameter("password")
                        .successHandler(customAuthenticationSuccessHandler)
                        .failureUrl("/login?error")
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .permitAll())
                .authorizeHttpRequests(registry -> {
                    registry.requestMatchers("/login", "/register", "/css/**", "/js/**", "/imgs/**", "/book-images/**", "/error").permitAll();
                    // Admin-only management
                    registry.requestMatchers("/admin/**").hasRole("ADMIN");
                    // Manager area: admin + manager (customers blocked)
                    registry.requestMatchers("/manager/**").hasAnyRole("ADMIN", "MANAGER");
                    // Customer area (and any other authenticated app page)
                    registry.requestMatchers("/", "/customer/**", "/cart/**", "/books/**", "/checkout/**", "/orders/**").hasAnyRole("CUSTOMER", "ADMIN", "MANAGER");
                    registry.anyRequest().authenticated();
                })
                .exceptionHandling(ex -> ex.accessDeniedPage("/access-denied"))
                .build();
    }
}
