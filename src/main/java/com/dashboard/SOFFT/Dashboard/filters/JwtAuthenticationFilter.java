package com.dashboard.SOFFT.Dashboard.filters;

import java.io.IOException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.dashboard.SOFFT.Dashboard.services.interfaces.IUserManagmentService;
import com.dashboard.SOFFT.Dashboard.services.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {
   private final JwtService jwtService;
   private final IUserManagmentService userManagmentService;

   @Override
   protected void doFilterInternal(@NonNull HttpServletRequest request,
         @NonNull HttpServletResponse response,
         @NonNull FilterChain filterChain) throws ServletException, IOException {

      try {
         System.out.println("=== JWT FILTER START ===");
         System.out.println("URI: " + request.getRequestURI());

         final String authHeader = request.getHeader("Authorization");
         System.out.println("Auth Header: " + authHeader);

         final String jwt;
         final String userEmail;

         if (StringUtils.isEmpty(authHeader) || !StringUtils.startsWith(authHeader, "Bearer ")) {
            System.out.println("No Bearer token found");
            filterChain.doFilter(request, response);
            return;
         }

         jwt = authHeader.substring(7);
         System.out.println("JWT extracted: " + jwt.substring(0, 20) + "...");

         userEmail = jwtService.extractUserName(jwt);
         System.out.println("Email extracted: " + userEmail);

         if (StringUtils.isNotEmpty(userEmail) && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = userManagmentService.userDetailsService().loadUserByUsername(userEmail);
            System.out.println("User loaded: " + userDetails.getUsername());
            System.out.println("User authorities: " + userDetails.getAuthorities());

            boolean isValid = jwtService.isTokenValid(jwt, userDetails);
            System.out.println("Token valid: " + isValid);

            if (isValid) {
               SecurityContext context = SecurityContextHolder.createEmptyContext();
               UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                     userDetails, null, userDetails.getAuthorities());

               System.out.println("AuthToken created with authorities: " + authToken.getAuthorities());

               authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
               context.setAuthentication(authToken);
               SecurityContextHolder.setContext(context);

               System.out.println("✅ Authentication SET successfully");
            } else {
               System.out.println("❌ Token validation FAILED");
            }
         } else {
            System.out.println("Email empty or authentication already set");
         }

         System.out.println("=== JWT FILTER END ===\n");

      } catch (Exception e) {
         log.error("❌ JWT FILTER EXCEPTION: {} | URI: {}", e.getMessage(), request.getRequestURI(), e);
         response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
         response.getWriter().write("JWT ERROR: " + e.getMessage());
         return;
      }

      filterChain.doFilter(request, response);
   }

}
