package com.coldchain360.config;
import com.coldchain360.entity.AppUser; import com.coldchain360.entity.Role; import com.coldchain360.repository.AppUserRepository; import com.coldchain360.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Value; import org.springframework.boot.CommandLineRunner; import org.springframework.context.annotation.Bean; import org.springframework.context.annotation.Configuration; import org.springframework.security.crypto.password.PasswordEncoder; import java.util.Set;
@Configuration public class AdminBootstrap {
 @Bean CommandLineRunner bootstrapAdmin(AppUserRepository users,RoleRepository roles,PasswordEncoder encoder,
  @Value("${ADMIN_USERNAME:}") String username,@Value("${ADMIN_EMAIL:}") String email,@Value("${ADMIN_PASSWORD:}") String password){
  return args->{if(username.isBlank()&&password.isBlank())return;if(username.isBlank()||email.isBlank()||password.length()<14)throw new IllegalStateException("Admin bootstrap requires ADMIN_USERNAME, ADMIN_EMAIL and an ADMIN_PASSWORD of at least 14 characters");
   Role admin=roles.findByRoleName("ROLE_ADMIN").orElseGet(()->roles.save(new Role("ROLE_ADMIN")));
   if(users.existsByUsername(username))return; AppUser u=new AppUser();u.setUsername(username);u.setEmail(email);u.setPassword(encoder.encode(password));u.setEnabled(true);u.setRoles(Set.of(admin));users.save(u);
  };
 }
}
