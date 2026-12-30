package com.example.GSTHub.Config;

import com.example.GSTHub.Model.Role;
import com.example.GSTHub.Model.User;
import com.example.GSTHub.Repository.RoleRepository;
import com.example.GSTHub.Repository.UserRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

@Configuration
@Profile("!test")
public class AdminBootstrap {
    @Bean
    @ConditionalOnProperty(name = "gsthub.bootstrap-admin.email")
    ApplicationRunner bootstrapAdmin(org.springframework.core.env.Environment env, UserRepository users,
                                     RoleRepository roles, PasswordEncoder encoder) {
        return args -> {
            String email = env.getRequiredProperty("gsthub.bootstrap-admin.email").toLowerCase();
            String password = env.getRequiredProperty("gsthub.bootstrap-admin.password");
            if (password.length() < 12) throw new IllegalStateException("GSTHUB_ADMIN_PASSWORD must contain at least 12 characters");
            if (users.existsByEmail(email)) return;
            Role role = roles.findByName("ADMIN").orElseGet(() -> {
                Role admin = new Role(); admin.setName("ADMIN"); return roles.save(admin);
            });
            User admin = new User(); admin.setRole(role);
            admin.setName(env.getProperty("gsthub.bootstrap-admin.name", "GSTHub Administrator"));
            admin.setEmail(email); admin.setPasswordHash(encoder.encode(password)); admin.setActive(true);
            admin.setCreatedAt(LocalDateTime.now()); admin.setUpdatedAt(admin.getCreatedAt()); users.save(admin);
        };
    }
}
