package com.example.userphoneapp.service;

import com.example.userphoneapp.dto.request.PhoneRequest;
import com.example.userphoneapp.dto.response.PhoneResponse;

import java.util.List;


public interface PhoneService {

    List<PhoneResponse> findAll();

    List<PhoneResponse> findByUserId(Long userId);

    PhoneResponse findById(Long id);

    PhoneResponse create(PhoneRequest request);

    PhoneResponse update(Long id, PhoneRequest request);

    void delete(Long id);
}