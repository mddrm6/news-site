package com.example.newssite.seeder;

import com.example.newssite.entity.Role;
import com.example.newssite.entity.User;
import com.example.newssite.repository.RoleRepository;
import com.example.newssite.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@Order(1)
public class RoleAndUserSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public RoleAndUserSeeder(RoleRepository roleRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        Role modRole = roleRepository.findByName("ROLE_MODERATOR")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_MODERATOR")));
        Role readerRole = roleRepository.findByName("ROLE_READER")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_READER")));

        if (userRepository.findByEmail("moderator@newssite.ru").isEmpty()) {
            User mod = new User();
            mod.setName("Главный модератор");
            mod.setEmail("moderator@newssite.ru");
            mod.setPassword(passwordEncoder.encode("password123"));
            mod.setRoles(Set.of(modRole));
            userRepository.save(mod);
            System.out.println("Создан модератор: moderator@newssite.ru / password123");
        }

        if (userRepository.findByEmail("reader@newssite.ru").isEmpty()) {
            User reader = new User();
            reader.setName("Обычный читатель");
            reader.setEmail("reader@newssite.ru");
            reader.setPassword(passwordEncoder.encode("password123"));
            reader.setRoles(Set.of(readerRole));
            userRepository.save(reader);
            System.out.println("Создан читатель: reader@newssite.ru / password123");
        }
    }
}