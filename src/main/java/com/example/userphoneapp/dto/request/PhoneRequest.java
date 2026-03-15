package com.example.userphoneapp.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PhoneRequest {

    @NotBlank(message = "Номер телефона не может быть пустым")
    @Pattern(
            regexp = "^\\+?[0-9]{7,15}$",
            message = "Неверный формат номера телефона (пример: +996700123456)"
    )
    private String phoneNumber;

    @NotNull(message = "Выберите пользователя")
    private Long userId;
}