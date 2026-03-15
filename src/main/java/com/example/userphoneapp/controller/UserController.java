package com.example.userphoneapp.controller;

import com.example.userphoneapp.dto.request.UserRequest;
import com.example.userphoneapp.dto.response.UserResponse;
import com.example.userphoneapp.exception.ResourceNotFoundException;
import com.example.userphoneapp.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public String list(Model model) {
        List<UserResponse> users = userService.findAll();
        model.addAttribute("users", users);
        return "users/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("userRequest", new UserRequest());
        model.addAttribute("formTitle", "Добавить пользователя");
        model.addAttribute("isEdit", false);
        return "users/form";
    }

    @PostMapping
    public String create(
            @Valid @ModelAttribute("userRequest") UserRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("formTitle", "Добавить пользователя");
            model.addAttribute("isEdit", false);
            return "users/form";
        }

        try {
            userService.create(request);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Пользователь " + request.getName() + " успешно добавлен!");
            return "redirect:/users";
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("formTitle", "Добавить пользователя");
            model.addAttribute("isEdit", false);
            return "users/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            UserResponse user = userService.findById(id);
            UserRequest userRequest = UserRequest.builder()
                    .name(user.getName())
                    .email(user.getEmail())
                    .dateOfBirth(user.getDateOfBirth())
                    .build();
            model.addAttribute("userRequest", userRequest);
            model.addAttribute("userId", id);
            model.addAttribute("formTitle", "Редактировать пользователя");
            model.addAttribute("isEdit", true);
            return "users/form";
        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/users";
        }
    }

    @PostMapping("/{id}/edit")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("userRequest") UserRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("userId", id);
            model.addAttribute("formTitle", "Редактировать пользователя");
            model.addAttribute("isEdit", true);
            return "users/form";
        }

        try {
            userService.update(id, request);
            redirectAttributes.addFlashAttribute("successMessage", "Пользователь успешно обновлён!");
            return "redirect:/users";
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("userId", id);
            model.addAttribute("formTitle", "Редактировать пользователя");
            model.addAttribute("isEdit", true);
            return "users/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Пользователь успешно удалён!");
        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/users";
    }
}