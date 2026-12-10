package vn.iotstar.service;

public interface EmailService {

    void sendOtpEmail(String to, String otp, String type);
}
