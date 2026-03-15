package com.example.userphoneapp.service.impl;

import com.example.userphoneapp.dto.request.PhoneRequest;
import com.example.userphoneapp.dto.response.PhoneResponse;
import com.example.userphoneapp.entity.Phone;
import com.example.userphoneapp.entity.User;
import com.example.userphoneapp.exception.ResourceNotFoundException;
import com.example.userphoneapp.repository.PhoneRepository;
import com.example.userphoneapp.repository.UserRepository;
import com.example.userphoneapp.service.PhoneService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PhoneServiceImpl implements PhoneService {

    private final PhoneRepository phoneRepository;
    private final UserRepository userRepository;

    @Override
    public List<PhoneResponse> findAll() {
        return phoneRepository.findAllWithUser()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<PhoneResponse> findByUserId(Long userId) {
        return phoneRepository.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public PhoneResponse findById(Long id) {
        Phone phone = phoneRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Телефон", id));
        return mapToResponse(phone);
    }

    @Override
    @Transactional
    public PhoneResponse create(PhoneRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь", request.getUserId()));

        if (phoneRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new IllegalArgumentException(
                    "Номер телефона (" + request.getPhoneNumber() + ") уже зарегистрирован"
            );
        }

        Phone phone = Phone.builder()
                .phoneNumber(request.getPhoneNumber())
                .user(user)
                .build();

        Phone savedPhone = phoneRepository.save(phone);
        return mapToResponse(savedPhone);
    }

    @Override
    @Transactional
    public PhoneResponse update(Long id, PhoneRequest request) {
        Phone phone = phoneRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Телефон", id));

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь", request.getUserId()));

        if (phoneRepository.existsByPhoneNumberAndIdNot(request.getPhoneNumber(), id)) {
            throw new IllegalArgumentException(
                    "Номер телефона (" + request.getPhoneNumber() + ") уже используется"
            );
        }

        phone.setPhoneNumber(request.getPhoneNumber());
        phone.setUser(user);

        Phone updatedPhone = phoneRepository.save(phone);
        return mapToResponse(updatedPhone);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!phoneRepository.existsById(id)) {
            throw new ResourceNotFoundException("Телефон", id);
        }
        phoneRepository.deleteById(id);
    }

    private PhoneResponse mapToResponse(Phone phone) {
        return PhoneResponse.builder()
                .id(phone.getId())
                .phoneNumber(phone.getPhoneNumber())
                .userId(phone.getUser().getId())
                .userName(phone.getUser().getName())
                .build();
    }
}