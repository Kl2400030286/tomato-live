package com.tomato.live.config;
import com.tomato.live.security.JwtAuthFilter;
import org.springframework.context.annotation.*; import org.springframework.http.HttpMethod; import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy; import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain; import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
@Configuration
public class SecurityConfig {
 @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
 @Bean SecurityFilterChain securityFilterChain(HttpSecurity http,JwtAuthFilter jwt)throws Exception{
  return http.csrf(csrf->csrf.disable()).cors(cors->{}).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
   .authorizeHttpRequests(a->a.requestMatchers("/api/auth/**","/api/admin/setup","/api/payments/webhook","/api/eval/**","/api/restaurants/*/menu","/docs/**","/swagger-ui/**","/v3/api-docs/**","/actuator/health").permitAll()
   .requestMatchers(HttpMethod.GET,"/api/orders/*/track").permitAll().anyRequest().authenticated())
   .formLogin(f->f.disable()).httpBasic(b->b.disable()).addFilterBefore(jwt,UsernamePasswordAuthenticationFilter.class).build();
 }
}
