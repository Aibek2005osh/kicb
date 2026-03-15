package com.example.userphoneapp.service;

import com.example.userphoneapp.dto.request.PhoneRequest;
import com.example.userphoneapp.dto.response.PhoneResponse;
import com.example.userphoneapp.entity.Phone;
import com.example.userphoneapp.entity.User;
import com.example.userphoneapp.exception.ResourceNotFoundException;
import com.example.userphoneapp.repository.PhoneRepository;
import com.example.userphoneapp.repository.UserRepository;
import com.example.userphoneapp.service.impl.PhoneServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PhoneServiceTest {

    @Mock
    private PhoneRepository phoneRepository;
    @Mock
    private UserRepository userRepository;
    @InjectMocks
    private PhoneServiceImpl phoneService;

    private User testUser;
    private Phone testPhone;
    private PhoneRequest testRequest;

    @BeforeEach
    void setUp() {
        testUser = User.builder().id(1L).name("Айбек").email("aibek@example.com").build();
        testPhone = Phone.builder().id(1L).phoneNumber("+996700123456").user(testUser).build();
        testRequest = PhoneRequest.builder().phoneNumber("+996700123456").userId(1L).build();
    }

    @Test
    @DisplayName("findAll: возвращает все телефоны")
    void findAll_ShouldReturnAllPhones() {
        when(phoneRepository.findAllWithUser()).thenReturn(List.of(testPhone));
        List<PhoneResponse> result = phoneService.findAll();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getPhoneNumber()).isEqualTo("+996700123456");
    }

    @Test
    @DisplayName("create: успешно добавляет новый телефон")
    void create_WithValidRequest_ShouldCreatePhone() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(phoneRepository.existsByPhoneNumber(anyString())).thenReturn(false);
        when(phoneRepository.save(any(Phone.class))).thenReturn(testPhone);
        assertThat(phoneService.create(testRequest).getPhoneNumber()).isEqualTo("+996700123456");
        verify(phoneRepository, times(1)).save(any(Phone.class));
    }

    @Test
    @DisplayName("create: выбрасывает исключение если пользователь не найден")
    void create_WithNonExistentUser_ShouldThrowException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        testRequest.setUserId(99L);
        assertThatThrownBy(() -> phoneService.create(testRequest))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(phoneRepository, never()).save(any());
    }

    @Test
    @DisplayName("create: выбрасывает исключение при дублирующемся номере")
    void create_WithDuplicateNumber_ShouldThrowException() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(phoneRepository.existsByPhoneNumber("+996700123456")).thenReturn(true);
        assertThatThrownBy(() -> phoneService.create(testRequest))
                .isInstanceOf(IllegalArgumentException.class);
        verify(phoneRepository, never()).save(any());
    }

    @Test
    @DisplayName("delete: успешно удаляет телефон")
    void delete_WithValidId_ShouldDeletePhone() {
        when(phoneRepository.existsById(1L)).thenReturn(true);
        doNothing().when(phoneRepository).deleteById(1L);
        assertThatNoException().isThrownBy(() -> phoneService.delete(1L));
        verify(phoneRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("findByUserId: возвращает телефоны пользователя")
    void findByUserId_ShouldReturnUserPhones() {
        when(phoneRepository.findByUserId(1L)).thenReturn(List.of(testPhone));
        assertThat(phoneService.findByUserId(1L)).hasSize(1);
    }
}