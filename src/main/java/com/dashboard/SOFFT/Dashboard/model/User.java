package com.dashboard.SOFFT.Dashboard.model;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class User implements UserDetails {
   private UUID id;

   private String fullName;

   private String email;

   private String password;

   private boolean enabled = true;
   private boolean accountNonExpired = true;
   private boolean accountNonLocked = true;
   private boolean credentialsNonExpired = true;

   public User(String fullName, String email, String password) {
      this.fullName = fullName;
      this.email = email;
      this.password = password;
      this.enabled = true;
      this.accountNonExpired = true;
      this.accountNonLocked = true;
      this.credentialsNonExpired = true;
   }

   @Override
   public Collection<? extends GrantedAuthority> getAuthorities() {
      return List.of(new SimpleGrantedAuthority("ROLE_USER"));
   }

   @Override
   public String getUsername() {
      return email;
   }

   @Override
   public String getPassword() {
      return password;
   }

   @Override
   public boolean isAccountNonExpired() {
      return accountNonExpired;
   }

   @Override
   public boolean isAccountNonLocked() {
      return accountNonLocked;
   }

   @Override
   public boolean isCredentialsNonExpired() {
      return credentialsNonExpired;
   }

   @Override
   public boolean isEnabled() {
      return enabled;
   }
}
