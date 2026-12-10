package vn.iotstar.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.iotstar.dto.RegisterDTO;
import vn.iotstar.dto.ResetPasswordDTO;
import vn.iotstar.entity.Role;
import vn.iotstar.entity.User;
import vn.iotstar.repository.RoleRepository;
import vn.iotstar.repository.UserRepository;
import vn.iotstar.service.AuthService;
import vn.iotstar.service.OtpService;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    public static final String OTP_TYPE_REGISTER = "REGISTER";
    public static final String OTP_TYPE_RESET_PASSWORD = "RESET_PASSWORD";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final OtpService otpService;

    @Override
    @Transactional
    public void register(RegisterDTO dto) {
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException("Mật khẩu xác nhận không khớp.");
        }
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new IllegalArgumentException("Username đã tồn tại.");
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Email đã được sử dụng.");
        }

        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new IllegalStateException("Không tìm thấy role ROLE_USER."));

        User user = User.builder()
                .username(dto.getUsername())
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .fullName(dto.getFullName())
                .enabled(false)
                .role(userRole)
                .build();

        userRepository.save(user);
        otpService.generateAndSendOtp(dto.getEmail(), OTP_TYPE_REGISTER);
    }

    @Override
    @Transactional
    public void verifyRegister(String email, String otp) {
        otpService.verifyOtp(email, otp, OTP_TYPE_REGISTER);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản với email: " + email));
        user.setEnabled(true);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void resendRegisterOtp(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản với email: " + email));
        if (user.isEnabled()) {
            throw new IllegalArgumentException("Tài khoản đã được kích hoạt trước đó.");
        }
        otpService.generateAndSendOtp(email, OTP_TYPE_REGISTER);
    }

    @Override
    @Transactional
    public void forgotPassword(String email) {
        userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản với email: " + email));
        otpService.generateAndSendOtp(email, OTP_TYPE_RESET_PASSWORD);
    }

    @Override
    @Transactional
    public void verifyResetOtp(String email, String otp) {
        otpService.verifyOtp(email, otp, OTP_TYPE_RESET_PASSWORD);
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordDTO dto) {
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException("Mật khẩu xác nhận không khớp.");
        }
        User user = userRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản với email: " + dto.getEmail()));
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        userRepository.save(user);
    }
}
