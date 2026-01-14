package com.dashboard.SOFFT.Dashboard.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig {

   @Bean
   public WebMvcConfigurer corsConfigurer() {
      return new WebMvcConfigurer() {
         @Override
         public void addCorsMappings(@NonNull CorsRegistry registry) {
            registry.addMapping("/**")
                  .allowedOrigins("http://localhost:5173", "http://localhost:5174", "http://145.220.74.148:3000", "https://worldbas.xyz", "https://acc.worldbas.xyz")
                  .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                  .allowedHeaders("*")
                  .exposedHeaders("Authorization")
                  .allowCredentials(true);
         }
      };
   }
}
