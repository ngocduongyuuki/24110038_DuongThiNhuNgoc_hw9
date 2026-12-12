package vn.iotstar.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import vn.iotstar.entity.Product;
import vn.iotstar.entity.Role;
import vn.iotstar.entity.User;
import vn.iotstar.repository.ProductRepository;
import vn.iotstar.repository.RoleRepository;
import vn.iotstar.repository.UserRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        roleRepository.findByName("ROLE_USER")
                .orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_USER").build()));

        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_ADMIN").build()));

        User admin = userRepository.findByUsername("admin")
                .orElseGet(() -> User.builder()
                        .username("admin")
                        .email("admin@iotstar.vn")
                        .password(passwordEncoder.encode("123456"))
                        .fullName("Quản trị viên")
                        .role(adminRole)
                        .enabled(true)
                        .build());
        if ("Administrator".equals(admin.getFullName()) || admin.getFullName() == null) {
            admin.setFullName("Quản trị viên");
        }
        admin = userRepository.save(admin);

        if (productRepository.count() == 0) {
            productRepository.save(Product.builder()
                    .name("Áo dài truyền thống lụa tơ tằm")
                    .description("Thiết kế thanh lịch với chất liệu lụa tơ tằm cao cấp, tôn dáng và thoáng mát.")
                    .price(new BigDecimal("1250000"))
                    .imageUrl("https://images.unsplash.com/photo-1583391733956-6c78276477e2?auto=format&fit=crop&w=600&q=80")
                    .user(admin)
                    .createdAt(LocalDateTime.now())
                    .build());

            productRepository.save(Product.builder()
                    .name("Túi xách da thủ công cao cấp")
                    .description("Túi xách da bò thật 100%, đường may tỉ mỉ, phù hợp đi làm và dự tiệc.")
                    .price(new BigDecimal("1890000"))
                    .imageUrl("https://images.unsplash.com/photo-1584917865442-de89df76afd3?auto=format&fit=crop&w=600&q=80")
                    .user(admin)
                    .createdAt(LocalDateTime.now())
                    .build());
        }
    }
}
