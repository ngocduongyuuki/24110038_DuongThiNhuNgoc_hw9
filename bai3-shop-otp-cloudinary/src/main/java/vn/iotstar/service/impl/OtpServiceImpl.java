package vn.iotstar.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.iotstar.entity.OtpToken;
import vn.iotstar.repository.OtpTokenRepository;
import vn.iotstar.service.EmailService;
import vn.iotstar.service.OtpService;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OtpServiceImpl implements OtpService {

    private static final int OTP_EXPIRY_MINUTES = 5;
    private static final int MAX_ATTEMPTS = 5;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final OtpTokenRepository otpTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    @Override
    @Transactional
    public void generateAndSendOtp(String email, String type) {
        otpTokenRepository.deleteByEmailAndType(email, type);

        String otp = String.format("%06d", SECURE_RANDOM.nextInt(1_000_000));
        LocalDateTime now = LocalDateTime.now();

        OtpToken token = OtpToken.builder()
                .email(email)
                .otpHash(passwordEncoder.encode(otp))
                .type(type)
                .expiresAt(now.plusMinutes(OTP_EXPIRY_MINUTES))
                .attempts(0)
                .used(false)
                .createdAt(now)
                .build();

        otpTokenRepository.save(token);
        emailService.sendOtpEmail(email, otp, type);
    }

    @Override
    @Transactional
    public void verifyOtp(String email, String otp, String type) {
        OtpToken token = otpTokenRepository
                .findTopByEmailAndTypeAndUsedFalseOrderByCreatedAtDesc(email, type)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy mã OTP hợp lệ. Vui lòng yêu cầu gửi lại mã."));

        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Mã OTP đã hết hạn. Vui lòng yêu cầu gửi lại mã mới.");
        }

        if (token.getAttempts() >= MAX_ATTEMPTS) {
            throw new IllegalArgumentException("Bạn đã nhập sai OTP quá 5 lần. Vui lòng yêu cầu gửi lại mã mới.");
        }

        if (!passwordEncoder.matches(otp, token.getOtpHash())) {
            token.setAttempts(token.getAttempts() + 1);
            otpTokenRepository.save(token);
            int remaining = MAX_ATTEMPTS - token.getAttempts();
            throw new IllegalArgumentException("Mã OTP không chính xác. Còn lại " + remaining + " lần thử.");
        }

        token.setUsed(true);
        otpTokenRepository.save(token);
    }
}
