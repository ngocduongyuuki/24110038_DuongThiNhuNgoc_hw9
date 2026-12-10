package vn.iotstar.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.iotstar.dto.ForgotPasswordDTO;
import vn.iotstar.dto.RegisterDTO;
import vn.iotstar.dto.ResetPasswordDTO;
import vn.iotstar.dto.VerifyOtpDTO;
import vn.iotstar.service.AuthService;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String showRegister(Model model) {
        if (!model.containsAttribute("registerDTO")) {
            model.addAttribute("registerDTO", new RegisterDTO());
        }
        return "auth/register";
    }

    @PostMapping("/register")
    public String doRegister(@Valid @ModelAttribute("registerDTO") RegisterDTO dto,
                             BindingResult result,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "auth/register";
        }
        try {
            authService.register(dto);
            redirectAttributes.addAttribute("email", dto.getEmail());
            redirectAttributes.addAttribute("type", "REGISTER");
            redirectAttributes.addFlashAttribute("message", "Đăng ký thành công! Vui lòng kiểm tra email để lấy mã OTP.");
            return "redirect:/verify-otp";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "auth/register";
        }
    }

    @GetMapping("/verify-otp")
    public String showVerifyOtp(@RequestParam(required = false) String email,
                                @RequestParam(defaultValue = "REGISTER") String type,
                                Model model) {
        VerifyOtpDTO dto = new VerifyOtpDTO();
        dto.setEmail(email);
        model.addAttribute("verifyOtpDTO", dto);
        model.addAttribute("type", type);
        return "auth/verify-otp";
    }

    @PostMapping("/verify-otp")
    public String doVerifyOtp(@Valid @ModelAttribute("verifyOtpDTO") VerifyOtpDTO dto,
                              BindingResult result,
                              @RequestParam(defaultValue = "REGISTER") String type,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        model.addAttribute("type", type);
        if (result.hasErrors()) {
            return "auth/verify-otp";
        }
        try {
            if ("RESET_PASSWORD".equals(type)) {
                authService.verifyResetOtp(dto.getEmail(), dto.getOtp());
                redirectAttributes.addAttribute("email", dto.getEmail());
                redirectAttributes.addFlashAttribute("message", "Xác thực OTP thành công! Vui lòng nhập mật khẩu mới.");
                return "redirect:/reset-password";
            } else {
                authService.verifyRegister(dto.getEmail(), dto.getOtp());
                redirectAttributes.addFlashAttribute("message", "Kích hoạt tài khoản thành công! Bạn có thể đăng nhập ngay.");
                return "redirect:/login";
            }
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "auth/verify-otp";
        }
    }

    @PostMapping("/resend-register-otp")
    public String resendRegisterOtp(@RequestParam String email, RedirectAttributes redirectAttributes) {
        try {
            authService.resendRegisterOtp(email);
            redirectAttributes.addFlashAttribute("message", "Đã gửi lại mã OTP mới tới email " + email);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        redirectAttributes.addAttribute("email", email);
        redirectAttributes.addAttribute("type", "REGISTER");
        return "redirect:/verify-otp";
    }

    @GetMapping("/forgot-password")
    public String showForgotPassword(Model model) {
        if (!model.containsAttribute("forgotPasswordDTO")) {
            model.addAttribute("forgotPasswordDTO", new ForgotPasswordDTO());
        }
        return "auth/forgot-password";
    }

    @PostMapping("/forgot-password")
    public String doForgotPassword(@Valid @ModelAttribute("forgotPasswordDTO") ForgotPasswordDTO dto,
                                   BindingResult result,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "auth/forgot-password";
        }
        try {
            authService.forgotPassword(dto.getEmail());
            redirectAttributes.addAttribute("email", dto.getEmail());
            redirectAttributes.addAttribute("type", "RESET_PASSWORD");
            redirectAttributes.addFlashAttribute("message", "Mã OTP đặt lại mật khẩu đã được gửi tới email của bạn.");
            return "redirect:/verify-otp";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "auth/forgot-password";
        }
    }

    @GetMapping("/reset-password")
    public String showResetPassword(@RequestParam String email, Model model) {
        ResetPasswordDTO dto = new ResetPasswordDTO();
        dto.setEmail(email);
        model.addAttribute("resetPasswordDTO", dto);
        return "auth/reset-password";
    }

    @PostMapping("/reset-password")
    public String doResetPassword(@Valid @ModelAttribute("resetPasswordDTO") ResetPasswordDTO dto,
                                  BindingResult result,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "auth/reset-password";
        }
        try {
            authService.resetPassword(dto);
            redirectAttributes.addFlashAttribute("message", "Đổi mật khẩu thành công! Vui lòng đăng nhập.");
            return "redirect:/login";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "auth/reset-password";
        }
    }
}
