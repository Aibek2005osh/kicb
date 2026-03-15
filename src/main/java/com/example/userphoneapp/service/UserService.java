package com.example.userphoneapp.service;

import com.example.userphoneapp.dto.request.UserRequest;
import com.example.userphoneapp.dto.response.UserResponse;

import java.util.List;

public interface UserService {

    List<UserResponse> findAll();

    UserResponse findById(Long id);

    UserResponse create(UserRequest request);

    UserResponse update(Long id, UserRequest request);

    void delete(Long id);
}