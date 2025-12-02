package com.appliancestore.controller;

import com.appliancestore.dto.LoginDTO;
import com.appliancestore.dto.UserDTO;
import com.appliancestore.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {
    
    private final UserService userService;
    
    public AuthController(UserService userService) {
        this.userService = userService;
    }
    
    @GetMapping("/login")
    public String loginPage(@ModelAttribute("loginDTO") LoginDTO loginDTO) {
        return "login";
    }
    
    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("userDTO", new UserDTO());
        return "register";
    }
    
    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("userDTO") UserDTO userDTO,
                          BindingResult bindingResult,
                          RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "register";
        }
        
        try {
            userService.createUser(userDTO);
            redirectAttributes.addFlashAttribute("successMessage", "register.success");
            return "redirect:/login";
        } catch (Exception e) {
            bindingResult.rejectValue("username", "error.userDTO", e.getMessage());
            return "register";
        }
    }
}


