package vn.iotstar.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import vn.iotstar.entity.Role;
import vn.iotstar.entity.User;
import vn.iotstar.repository.RoleRepository;
import vn.iotstar.repository.UserRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        Role userRole = roleRepository.findByNameIgnoreCase("USER")
                .orElseGet(() -> roleRepository.save(Role.builder().name("USER").build()));

        Role adminRole = roleRepository.findByNameIgnoreCase("ADMIN")
                .orElseGet(() -> roleRepository.save(Role.builder().name("ADMIN").build()));

        List<String> validEmails = List.of("admin@gmail.com", "user@gmail.com");
        userRepository.findAll().stream()
                .filter(u -> !validEmails.contains(u.getEmail().toLowerCase()))
                .forEach(userRepository::delete);

        upsertUser("admin@gmail.com", "Quản trị viên", adminRole);
        upsertUser("user@gmail.com", "Người dùng", userRole);
    }

    private void upsertUser(String email, String fullName, Role role) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseGet(() -> User.builder().email(email).build());
        user.setPassword(passwordEncoder.encode("123456"));
        user.setFullName(fullName);
        user.setRole(role);
        user.setEnabled(true);
        userRepository.save(user);
    }
}
