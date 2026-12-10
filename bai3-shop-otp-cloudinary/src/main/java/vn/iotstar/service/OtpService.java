package vn.iotstar.service;

public interface OtpService {

    void generateAndSendOtp(String email, String type);

    void verifyOtp(String email, String otp, String type);
}
