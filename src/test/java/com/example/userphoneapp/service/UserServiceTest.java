package com.example.userphoneapp.service;

import com.example.userphoneapp.dto.request.UserRequest;
import com.example.userphoneapp.dto.response.UserResponse;
import com.example.userphoneapp.entity.User;
import com.example.userphoneapp.exception.ResourceNotFoundException;
import com.example.userphoneapp.repository.UserRepository;
import com.example.userphoneapp.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @InjectMocks
    private UserServiceImpl userService;

    private User testUser;
    private UserRequest testRequest;

    @BeforeEach
    void setUp() {
        testUser = User.builder().id(1L).name("Айбек").email("aibek@example.com")
                .dateOfBirth(LocalDate.of(1995, 5, 15)).build();
        testRequest = UserRequest.builder().name("Айбек").email("aibek@example.com")
                .dateOfBirth(LocalDate.of(1995, 5, 15)).build();
    }

    @Test
    @DisplayName("findAll: возвращает всех пользователей")
    void findAll_ShouldReturnAllUsers() {
        when(userRepository.findAllWithPhones()).thenReturn(List.of(testUser));
        List<UserResponse> result = userService.findAll();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Айбек");
        verify(userRepository, times(1)).findAllWithPhones();
    }

    @Test
    @DisplayName("findAll: возвращает пустой список")
    void findAll_WhenEmpty_ShouldReturnEmptyList() {
        when(userRepository.findAllWithPhones()).thenReturn(List.of());
        assertThat(userService.findAll()).isEmpty();
    }

    @Test
    @DisplayName("findById: возвращает пользователя по корректному ID")
    void findById_WithValidId_ShouldReturnUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        assertThat(userService.findById(1L).getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("findById: выбрасывает исключение при неверном ID")
    void findById_WithInvalidId_ShouldThrowException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> userService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("create: успешно создаёт пользователя")
    void create_WithValidRequest_ShouldCreateUser() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        assertThat(userService.create(testRequest).getEmail()).isEqualTo("aibek@example.com");
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("create: выбрасывает исключение при дублирующемся email")
    void create_WithDuplicateEmail_ShouldThrowException() {
        when(userRepository.findByEmail("aibek@example.com")).thenReturn(Optional.of(testUser));
        assertThatThrownBy(() -> userService.create(testRequest))
                .isInstanceOf(IllegalArgumentException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("delete: успешно удаляет пользователя")
    void delete_WithValidId_ShouldDeleteUser() {
        when(userRepository.existsById(1L)).thenReturn(true);
        doNothing().when(userRepository).deleteById(1L);
        assertThatNoException().isThrownBy(() -> userService.delete(1L));
        verify(userRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("delete: выбрасывает исключение при отсутствующем ID")
    void delete_WithNonExistentId_ShouldThrowException() {
        when(userRepository.existsById(99L)).thenReturn(false);
        assertThatThrownBy(() -> userService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(userRepository, never()).deleteById(any());
    }
}