package vn.iotstar.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.iotstar.dto.UserDTO;
import vn.iotstar.service.UserService;

@Controller
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String keyword,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "8") int size,
                       Model model) {
        Page<UserDTO> users = userService.search(
                keyword,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"))
        );
        model.addAttribute("users", users);
        model.addAttribute("keyword", keyword);
        return "users/list";
    }

    @GetMapping("/create")
    public String showCreate(Model model) {
        UserDTO dto = new UserDTO();
        dto.setEnabled(true);
        dto.setRoleName("ROLE_USER");
        model.addAttribute("userDTO", dto);
        model.addAttribute("isEdit", false);
        return "users/form";
    }

    @PostMapping("/create")
    public String doCreate(@Valid @ModelAttribute("userDTO") UserDTO dto,
                           BindingResult result,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("isEdit", false);
            return "users/form";
        }
        try {
            userService.create(dto);
            redirectAttributes.addFlashAttribute("message", "Tạo người dùng thành công (mật khẩu mặc định: 123456).");
            return "redirect:/users";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("isEdit", false);
            return "users/form";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEdit(@PathVariable Long id, Model model) {
        model.addAttribute("userDTO", userService.findById(id));
        model.addAttribute("isEdit", true);
        return "users/form";
    }

    @PostMapping("/edit/{id}")
    public String doEdit(@PathVariable Long id,
                         @Valid @ModelAttribute("userDTO") UserDTO dto,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        System.out.println("FullName nhận được: " + dto.getFullName());
        if (result.hasErrors()) {
            model.addAttribute("isEdit", true);
            return "users/form";
        }
        try {
            userService.update(id, dto);
            redirectAttributes.addFlashAttribute("message", "Cập nhật người dùng thành công.");
            return "redirect:/users";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("isEdit", true);
            return "users/form";
        }
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.delete(id);
            redirectAttributes.addFlashAttribute("message", "Xóa người dùng thành công.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Không thể xóa người dùng: " + e.getMessage());
        }
        return "redirect:/users";
    }
}
