package com.example.userphoneapp.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PhoneResponse {

    private Long id;
    private String phoneNumber;
    private Long userId;
    private String userName;
}