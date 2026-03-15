package com.example.userphoneapp.service.impl;

import com.example.userphoneapp.dto.request.UserRequest;
import com.example.userphoneapp.dto.response.PhoneResponse;
import com.example.userphoneapp.dto.response.UserResponse;
import com.example.userphoneapp.entity.User;
import com.example.userphoneapp.exception.ResourceNotFoundException;
import com.example.userphoneapp.repository.UserRepository;
import com.example.userphoneapp.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public List<UserResponse> findAll() {
        return userRepository.findAllWithPhones()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public UserResponse findById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь", id));
        return mapToResponse(user);
    }

    @Override
    @Transactional
    public UserResponse create(UserRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException(
                    "Email (" + request.getEmail() + ") уже зарегистрирован"
            );
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .dateOfBirth(request.getDateOfBirth())
                .build();

        User savedUser = userRepository.save(user);
        return mapToResponse(savedUser);
    }

    @Override
    @Transactional
    public UserResponse update(Long id, UserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь", id));

        if (userRepository.existsByEmailAndIdNot(request.getEmail(), id)) {
            throw new IllegalArgumentException(
                    "Email (" + request.getEmail() + ") уже используется другим пользователем"
            );
        }

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setDateOfBirth(request.getDateOfBirth());

        User updatedUser = userRepository.save(user);
        return mapToResponse(updatedUser);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("Пользователь", id);
        }
        userRepository.deleteById(id);
    }

    private UserResponse mapToResponse(User user) {
        List<PhoneResponse> phoneResponses = user.getPhones() == null ? List.of() :
                user.getPhones().stream()
                        .map(phone -> PhoneResponse.builder()
                                .id(phone.getId())
                                .phoneNumber(phone.getPhoneNumber())
                                .userId(user.getId())
                                .userName(user.getName())
                                .build())
                        .collect(Collectors.toList());

        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .dateOfBirth(user.getDateOfBirth())
                .phones(phoneResponses)
                .build();
    }
}