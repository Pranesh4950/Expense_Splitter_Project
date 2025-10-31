package com.example.expensesplitter;

import com.example.expensesplitter.dto.AuthRequest;
import com.example.expensesplitter.entity.User;
import com.example.expensesplitter.repository.UserRepository;
import com.example.expensesplitter.service.UserService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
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
    void testLoginSuccess() {

        AuthRequest req = new AuthRequest();
        req.setEmail("test@x.com");
        req.setPassword("1234");

        User u = new User();
        u.setEmail("test@x.com");
        u.setPasswordHash("encoded");

        when(userRepository.findByEmail("test@x.com"))
                .thenReturn(Optional.of(u));

        when(passwordEncoder.matches("1234", "encoded"))
                .thenReturn(true);

        User result = userService.login(req);

        assertNotNull(result);
        assertEquals("test@x.com", result.getEmail());
    }
}
