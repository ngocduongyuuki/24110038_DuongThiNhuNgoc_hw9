package vn.iotstar.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import vn.iotstar.service.EmailService;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:noreply@iotstar.vn}")
    private String fromEmail;

    @Override
    public void sendOtpEmail(String to, String otp, String type) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(to);

        if ("REGISTER".equals(type)) {
            message.setSubject("[IOTSTAR SHOP] Mã OTP xác thực đăng ký tài khoản");
            message.setText("Xin chào,\n\nMã OTP xác thực đăng ký của bạn là: " + otp
                    + "\nMã có hiệu lực trong 5 phút. Vui lòng không chia sẻ mã này cho bất kỳ ai.");
        } else {
            message.setSubject("[IOTSTAR SHOP] Mã OTP đặt lại mật khẩu");
            message.setText("Xin chào,\n\nMã OTP đặt lại mật khẩu của bạn là: " + otp
                    + "\nMã có hiệu lực trong 5 phút. Vui lòng không chia sẻ mã này cho bất kỳ ai.");
        }

        mailSender.send(message);
    }
}
