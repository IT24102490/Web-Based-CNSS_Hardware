package com.example.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.server.model.LoginResponse;
import com.example.server.model.User;
import com.example.server.model.UserAccountRequest;
import com.example.server.repository.UserRepository;
import com.example.server.service.AuthService;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AuthService authService;

    @Test
    void updateUser_updatesUserDetailsAndPassword() {
        User existingUser = new User("kasun", "oldhash", "Kasun Perera", "ORDER_MANAGER", "Homagama");
        existingUser.setId(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
        when(userRepository.findByUsername("newkasun")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserAccountRequest request = new UserAccountRequest();
        request.setUsername("newkasun");
        request.setPassword("newpass123");
        request.setDisplayName("Kasun Updated");
        request.setRole("ADMIN");
        request.setBranch("Kotte");

        LoginResponse result = authService.updateUser(1L, request);

        assertEquals("newkasun", result.getUsername());
        assertEquals("Kasun Updated", result.getDisplayName());
        assertEquals("ADMIN", result.getRole());
        assertEquals("Kotte", result.getBranch());
        assertNotEquals("oldhash", existingUser.getPasswordHash());
    }
}
