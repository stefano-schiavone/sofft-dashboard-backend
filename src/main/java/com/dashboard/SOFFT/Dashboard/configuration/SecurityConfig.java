package com.dashboard.SOFFT.Dashboard.configuration;

import static org.springframework.security.config.Customizer.withDefaults;

import com.dashboard.SOFFT.Dashboard.filters.JwtAuthenticationFilter;
import com.dashboard.SOFFT.Dashboard.services.interfaces.IUserManagmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

   private final JwtAuthenticationFilter jwtAuthentificationFilter;
   private final IUserManagmentService userManagmentService;
   private final PasswordEncoder passwordEncoder;

   @Bean
   public AuthenticationProvider authenticationProvider() {
      DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
      authProvider.setUserDetailsService(userManagmentService.userDetailsService());
      authProvider.setPasswordEncoder(passwordEncoder);
      return authProvider;
   }

   @Bean
   public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
         throws Exception {
      return config.getAuthenticationManager();
   }

   @Bean
   public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
      http.csrf(csrf -> csrf.disable())
            .sessionManagement(
                  session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(
                  authorize -> authorize
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/api/auth/login", "/ws/**", "/api", "/error", "/api/ai/**",
                              "/api/addresses/stream")
                        .permitAll()
                        // .requestMatchers("/api/**").authenticated()
                        .anyRequest()
                        .authenticated())

            .cors(withDefaults())
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtAuthentificationFilter, UsernamePasswordAuthenticationFilter.class);

      return http.build();
   }
}
