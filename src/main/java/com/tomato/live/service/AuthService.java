package com.tomato.live.service;
import com.tomato.live.dto.*; import com.tomato.live.entity.*; import com.tomato.live.enums.UserRole; import com.tomato.live.repository.*;
import com.tomato.live.security.JwtService; import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
@Service
public class AuthService {
 private final UserRepository users; private final CustomerRepository customers; private final PasswordEncoder encoder; private final JwtService jwt;
 public AuthService(UserRepository u,CustomerRepository c,PasswordEncoder e,JwtService j){users=u;customers=c;encoder=e;jwt=j;}
 @Transactional public AuthResponse register(RegisterRequest r){if(users.existsByEmail(r.email()))throw new IllegalStateException("Email is already registered");
  UserRole role;try{role=UserRole.valueOf(r.role().toUpperCase());}catch(Exception e){throw new IllegalArgumentException("Role must be CUSTOMER, RESTAURANT, RIDER or ADMIN");}
  if(role!=UserRole.CUSTOMER)throw new IllegalArgumentException("Public registration is available for CUSTOMER only. Use evaluation setup or admin provisioning for other roles.");
  User u=new User();u.setEmail(r.email());u.setPassword(encoder.encode(r.password()));u.setName(r.name());u.setRole(role);users.save(u);
  Customer c=new Customer();c.setUser(u);customers.save(c);return response(u);
 }
 public AuthResponse login(LoginRequest r){User u=users.findByEmail(r.email()).orElseThrow(()->new IllegalArgumentException("Invalid email or password"));if(!u.isEnabled())throw new IllegalArgumentException("Account is disabled");if(!encoder.matches(r.password(),u.getPassword()))throw new IllegalArgumentException("Invalid email or password");return response(u);}
 private AuthResponse response(User u){return new AuthResponse(jwt.generate(u.getEmail(),u.getRole().name()),"Bearer",u.getId(),u.getEmail(),u.getRole().name());}
}
