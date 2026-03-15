package com.example.userphoneapp.dto.response;

import lombok.*;

import java.time.LocalDate;
import java.util.List;
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {

    private Long id;
    private String name;
    private String email;
    private LocalDate dateOfBirth;

    private List<com.example.userphoneapp.dto.response.PhoneResponse> phones;

    public int getPhoneCount() {
        return phones != null ? phones.size() : 0;
    }
}