package com.gluttonous.config;

import com.gluttonous.model.LoginProvider;
import com.gluttonous.model.User;
import com.gluttonous.model.UserRole;
import com.gluttonous.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ConditionalOnProperty(name = "app.admin.bootstrap.enabled", havingValue = "true")
public class AdminUserInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final String username;
    private final String password;
    private final String phone;

    public AdminUserInitializer(
            UserRepository userRepository,
            @Value("${app.admin.bootstrap.username:admin}") String username,
            @Value("${app.admin.bootstrap.password:Admin123456}") String password,
            @Value("${app.admin.bootstrap.phone:}") String phone
    ) {
        this.userRepository = userRepository;
        this.username = username;
        this.password = password;
        this.phone = phone;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.existsByUsername(username)) {
            return;
        }
        userRepository.save(new User(
                username,
                passwordEncoder.encode(password),
                phone == null || phone.isBlank() ? null : phone,
                LoginProvider.PASSWORD,
                UserRole.ADMIN,
                null,
                null
        ));
    }
}
