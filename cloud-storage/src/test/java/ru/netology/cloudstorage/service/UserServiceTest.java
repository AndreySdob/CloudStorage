package ru.netology.cloudstorage.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.netology.cloudstorage.entity.UserEntity;
import ru.netology.cloudstorage.exception.UserNotFoundException;
import ru.netology.cloudstorage.repository.UserRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void getUserByLogin_Success() {
        UserEntity user = UserEntity.builder()
                .id(1L)
                .login("testuser")
                .password("encodedPassword")
                .enabled(true)
                .build();

        when(userRepository.findByLogin("testuser")).thenReturn(Optional.of(user));

        UserEntity result = userService.getUserByLogin("testuser");

        assertNotNull(result);
        assertEquals("testuser", result.getLogin());
        assertEquals("encodedPassword", result.getPassword());
    }

    @Test
    void getUserByLogin_NotFound() {
        when(userRepository.findByLogin("nonexistent")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> {
            userService.getUserByLogin("nonexistent");
        });
    }

    @Test
    void getUserByUsername_Success() {
        UserEntity user = UserEntity.builder()
                .id(1L)
                .login("testuser")
                .password("encodedPassword")
                .enabled(true)
                .build();

        when(userRepository.findByLogin("testuser")).thenReturn(Optional.of(user));

        UserEntity result = userService.getUserByUsername("testuser");

        assertNotNull(result);
        assertEquals("testuser", result.getLogin());
    }




    @Test
    void loadUserByUsername_Success() {
        UserEntity user = UserEntity.builder()
                .id(1L)
                .login("testuser")
                .password("encodedPassword")
                .enabled(true)
                .build();

        when(userRepository.findByLogin("testuser")).thenReturn(Optional.of(user));

        UserDetails userDetails = userService.loadUserByUsername("testuser");

        assertNotNull(userDetails);
        assertEquals("testuser", userDetails.getUsername());
        assertEquals("encodedPassword", userDetails.getPassword());
        assertTrue(userDetails.isEnabled());
    }

    @Test
    void loadUserByUsername_UserNotFound() {
        when(userRepository.findByLogin("nonexistent")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> {
            userService.loadUserByUsername("nonexistent");
        });
    }

    @Test
    void loadUserByUsername_UserDisabled() {
        UserEntity user = UserEntity.builder()
                .id(1L)
                .login("disableduser")
                .password("encodedPassword")
                .enabled(false)
                .build();

        when(userRepository.findByLogin("disableduser")).thenReturn(Optional.of(user));

        UserDetails userDetails = userService.loadUserByUsername("disableduser");

        assertNotNull(userDetails);
        assertFalse(userDetails.isEnabled());
    }

    @Test
    void createUser_Success() {
        when(passwordEncoder.encode("password")).thenReturn("encodedPassword");
        when(userRepository.save(any(UserEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserEntity user = userService.createUser("newuser", "password");

        assertNotNull(user);
        assertEquals("newuser", user.getLogin());
        assertEquals("encodedPassword", user.getPassword());
        assertTrue(user.isEnabled());

        verify(userRepository, times(1)).save(any(UserEntity.class));
        verify(passwordEncoder, times(1)).encode("password");
    }

    @Test
    void userExists_ReturnsTrue() {
        when(userRepository.existsByLogin("existinguser")).thenReturn(true);
        assertTrue(userService.userExists("existinguser"));
    }

    @Test
    void userExists_ReturnsFalse() {
        when(userRepository.existsByLogin("nonexistent")).thenReturn(false);
        assertFalse(userService.userExists("nonexistent"));
    }
}