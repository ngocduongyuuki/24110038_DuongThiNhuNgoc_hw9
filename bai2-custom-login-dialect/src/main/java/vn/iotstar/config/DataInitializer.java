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

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_USER").build()));

        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_ADMIN").build()));

        upsertUser("user01", "user01@gmail.com", "Người dùng 01", userRole);
        upsertUser("admin", "admin@gmail.com", "Quản trị viên", adminRole);
    }

    private void upsertUser(String username, String email, String fullName, Role role) {
        User user = userRepository.findByUsername(username)
                .or(() -> userRepository.findByEmail(email))
                .orElseGet(() -> User.builder().username(username).email(email).build());
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode("123456"));
        user.setFullName(fullName);
        if (user.getImages() == null || user.getImages().isBlank()) {
            user.setImages("/images/avatar-default.png");
        }
        user.setRole(role);
        user.setEnabled(true);
        userRepository.save(user);
    }
}
