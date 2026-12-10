package vn.iotstar.service;

import vn.iotstar.dto.RegisterDTO;
import vn.iotstar.dto.ResetPasswordDTO;

public interface AuthService {

    void register(RegisterDTO dto);

    void verifyRegister(String email, String otp);

    void resendRegisterOtp(String email);

    void forgotPassword(String email);

    void verifyResetOtp(String email, String otp);

    void resetPassword(ResetPasswordDTO dto);
}
