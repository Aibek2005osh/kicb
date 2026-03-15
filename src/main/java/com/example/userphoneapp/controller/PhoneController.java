package com.example.userphoneapp.controller;

import com.example.userphoneapp.dto.request.PhoneRequest;
import com.example.userphoneapp.dto.response.PhoneResponse;
import com.example.userphoneapp.dto.response.UserResponse;
import com.example.userphoneapp.exception.ResourceNotFoundException;
import com.example.userphoneapp.service.PhoneService;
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
@RequestMapping("/phones")
@RequiredArgsConstructor
public class PhoneController {

    private final PhoneService phoneService;
    private final UserService userService;

    @GetMapping
    public String list(Model model) {
        List<PhoneResponse> phones = phoneService.findAll();
        model.addAttribute("phones", phones);
        return "phones/list";
    }

    @GetMapping("/new")
    public String createForm(
            @RequestParam(required = false) Long userId,
            Model model,
            RedirectAttributes redirectAttributes) {

        List<UserResponse> users = userService.findAll();
        if (users.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Сначала добавьте пользователя!");
            return "redirect:/users/new";
        }

        PhoneRequest phoneRequest = new PhoneRequest();
        if (userId != null) {
            phoneRequest.setUserId(userId);
        }

        model.addAttribute("phoneRequest", phoneRequest);
        model.addAttribute("users", users);
        model.addAttribute("formTitle", "Добавить новый телефон");
        model.addAttribute("isEdit", false);
        return "phones/form";
    }

    @PostMapping
    public String create(
            @Valid @ModelAttribute("phoneRequest") PhoneRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("users", userService.findAll());
            model.addAttribute("formTitle", "Добавить новый телефон");
            model.addAttribute("isEdit", false);
            return "phones/form";
        }

        try {
            phoneService.create(request);
            redirectAttributes.addFlashAttribute("successMessage", "Номер телефона успешно добавлен!");
            return "redirect:/phones";
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("users", userService.findAll());
            model.addAttribute("formTitle", "Добавить новый телефон");
            model.addAttribute("isEdit", false);
            return "phones/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            PhoneResponse phone = phoneService.findById(id);
            PhoneRequest phoneRequest = PhoneRequest.builder()
                    .phoneNumber(phone.getPhoneNumber())
                    .userId(phone.getUserId())
                    .build();
            model.addAttribute("phoneRequest", phoneRequest);
            model.addAttribute("phoneId", id);
            model.addAttribute("users", userService.findAll());
            model.addAttribute("formTitle", "Редактировать телефон");
            model.addAttribute("isEdit", true);
            return "phones/form";
        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/phones";
        }
    }

    @PostMapping("/{id}/edit")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("phoneRequest") PhoneRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("phoneId", id);
            model.addAttribute("users", userService.findAll());
            model.addAttribute("formTitle", "Редактировать телефон");
            model.addAttribute("isEdit", true);
            return "phones/form";
        }

        try {
            phoneService.update(id, request);
            redirectAttributes.addFlashAttribute("successMessage", "Номер телефона успешно обновлён!");
            return "redirect:/phones";
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("phoneId", id);
            model.addAttribute("users", userService.findAll());
            model.addAttribute("formTitle", "Редактировать телефон");
            model.addAttribute("isEdit", true);
            return "phones/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            phoneService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Номер телефона успешно удалён!");
        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/phones";
    }
}