package vn.iotstar.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.iotstar.dto.ProductDTO;
import vn.iotstar.security.CustomUserDetails;
import vn.iotstar.service.ProductService;

@Controller
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String keyword,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "8") int size,
                       Model model) {
        Page<ProductDTO> products = productService.search(
                keyword,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"))
        );
        model.addAttribute("products", products);
        model.addAttribute("keyword", keyword);
        return "products/list";
    }

    @GetMapping("/create")
    public String showCreate(Model model) {
        model.addAttribute("productDTO", new ProductDTO());
        model.addAttribute("isEdit", false);
        return "products/form";
    }

    @PostMapping("/create")
    public String doCreate(@Valid @ModelAttribute("productDTO") ProductDTO dto,
                           BindingResult result,
                           @AuthenticationPrincipal CustomUserDetails currentUser,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("isEdit", false);
            return "products/form";
        }
        try {
            productService.create(dto, currentUser.getId());
            redirectAttributes.addFlashAttribute("message", "Thêm sản phẩm thành công.");
            return "redirect:/products";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("isEdit", false);
            return "products/form";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEdit(@PathVariable Long id, Model model) {
        model.addAttribute("productDTO", productService.findById(id));
        model.addAttribute("isEdit", true);
        return "products/form";
    }

    @PostMapping("/edit/{id}")
    public String doEdit(@PathVariable Long id,
                         @Valid @ModelAttribute("productDTO") ProductDTO dto,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("isEdit", true);
            return "products/form";
        }
        try {
            productService.update(id, dto);
            redirectAttributes.addFlashAttribute("message", "Cập nhật sản phẩm thành công.");
            return "redirect:/products";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("isEdit", true);
            return "products/form";
        }
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            productService.delete(id);
            redirectAttributes.addFlashAttribute("message", "Xóa sản phẩm thành công.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Không thể xóa sản phẩm: " + e.getMessage());
        }
        return "redirect:/products";
    }
}
