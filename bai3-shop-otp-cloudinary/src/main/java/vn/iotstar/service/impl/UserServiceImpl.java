package vn.iotstar.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.iotstar.dto.UserDTO;
import vn.iotstar.entity.Role;
import vn.iotstar.entity.User;
import vn.iotstar.mapper.UserMapper;
import vn.iotstar.repository.RoleRepository;
import vn.iotstar.repository.UserRepository;
import vn.iotstar.service.UserService;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public Page<UserDTO> search(String keyword, Pageable pageable) {
        return userRepository.search(keyword, pageable).map(user -> {
            UserDTO dto = userMapper.toDTO(user);
            dto.setProductCount(userRepository.countProductsByUserId(user.getId()));
            return dto;
        });
    }

    @Override
    @Transactional(readOnly = true)
    public UserDTO findById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng ID: " + id));
        UserDTO dto = userMapper.toDTO(user);
        dto.setProductCount(userRepository.countProductsByUserId(user.getId()));
        return dto;
    }

    @Override
    @Transactional
    public UserDTO create(UserDTO dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new IllegalArgumentException("Username đã tồn tại.");
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Email đã tồn tại.");
        }

        String roleName = (dto.getRoleName() == null || dto.getRoleName().isBlank())
                ? "ROLE_USER"
                : dto.getRoleName();
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy vai trò: " + roleName));

        User user = userMapper.toEntity(dto);
        user.setPassword(passwordEncoder.encode("123456"));
        user.setRole(role);
        User saved = userRepository.save(user);
        return userMapper.toDTO(saved);
    }

    @Override
    @Transactional
    public UserDTO update(Long id, UserDTO dto) {
        User existing = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng ID: " + id));

        if (!existing.getUsername().equalsIgnoreCase(dto.getUsername())
                && userRepository.existsByUsername(dto.getUsername())) {
            throw new IllegalArgumentException("Username đã tồn tại.");
        }
        if (!existing.getEmail().equalsIgnoreCase(dto.getEmail())
                && userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Email đã tồn tại.");
        }

        String roleName = (dto.getRoleName() == null || dto.getRoleName().isBlank())
                ? existing.getRole().getName()
                : dto.getRoleName();
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy vai trò: " + roleName));

        existing.setUsername(dto.getUsername());
        existing.setEmail(dto.getEmail());
        existing.setFullName(dto.getFullName());
        existing.setEnabled(dto.isEnabled());
        existing.setRole(role);

        User saved = userRepository.save(existing);
        UserDTO result = userMapper.toDTO(saved);
        result.setProductCount(userRepository.countProductsByUserId(saved.getId()));
        return result;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!userRepository.existsById(id)) {
            throw new IllegalArgumentException("Không tìm thấy người dùng ID: " + id);
        }
        userRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public long countUsers() {
        return userRepository.count();
    }
}
