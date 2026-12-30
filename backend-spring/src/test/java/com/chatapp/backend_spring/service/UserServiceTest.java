package com.chatapp.backend_spring.service;
import com.chatapp.backend_spring.exception.UserNotFoundException;
import com.chatapp.backend_spring.exception.UsernameAlreadyExistsException;
import com.chatapp.backend_spring.model.User;
import com.chatapp.backend_spring.model.dto.request.UpdateUsernameRequest;
import com.chatapp.backend_spring.model.dto.response.UserResponse;
import com.chatapp.backend_spring.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.CacheManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.mockito.ArgumentCaptor;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CacheManager cacheManager;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "harish@test.com",
                        null
                )
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldReturnCurrentUserProfile(){
        User user = new User();
        user.setId(1L);
        user.setUsername("harish");
        user.setEmail("harish@test.com");

        when(userRepository.findByEmail("harish@test.com"))
                .thenReturn(Optional.of(user));

        UserResponse result = userService.getCurrentUserProfile();

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("harish", result.getUsername());
        assertEquals("harish@test.com", result.getEmail());

    }

    @Test
    void shouldThrowUserNotFoundExceptionWhenUserDoesNotExist() {

        // Arrange
        when(userRepository.findByEmail("harish@test.com"))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                UserNotFoundException.class,
                () -> userService.getCurrentUserProfile()
        );

        // Verify
        verify(userRepository, times(1))
                .findByEmail("harish@test.com");
    }

    @Test
    void shouldThrowExceptionWhenNewUsernameIsSameAsCurrentUsername() {

        User user = new User();
        user.setId(1L);
        user.setUsername("harish");
        user.setEmail("harish@test.com");

        when(userRepository.findByEmail("harish@test.com"))
                .thenReturn(Optional.of(user));

        UpdateUsernameRequest request = new UpdateUsernameRequest();
        request.setUsername("harish");

        assertThrows(
                IllegalArgumentException.class,
                () -> userService.updateUsername(request)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenUsernameAlreadyExists() {

        User user = new User();
        user.setId(1L);
        user.setUsername("harish");
        user.setEmail("harish@test.com");

        when(userRepository.findByEmail("harish@test.com"))
                .thenReturn(Optional.of(user));

        when(userRepository.existsByUsername("developer"))
                .thenReturn(true);

        UpdateUsernameRequest request = new UpdateUsernameRequest();
        request.setUsername("developer");

        assertThrows(
                UsernameAlreadyExistsException.class,
                () -> userService.updateUsername(request)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldCaptureUpdatedUserBeforeSaving() {

        // Arrange: Existing user
        User user = new User();
        user.setId(1L);
        user.setUsername("harish");
        user.setEmail("harish@test.com");

        when(userRepository.findByEmail("harish@test.com"))
                .thenReturn(Optional.of(user));

        when(userRepository.existsByUsername("developer"))
                .thenReturn(false);

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UpdateUsernameRequest request = new UpdateUsernameRequest();
        request.setUsername("developer");

        // Act
        ArgumentCaptor<User> userCaptor =
                ArgumentCaptor.forClass(User.class);

        // Assert / Verify
        assertDoesNotThrow(() -> userService.updateUsername(request));

        verify(userRepository).save(userCaptor.capture());

        User capturedUser = userCaptor.getValue();

        assertEquals("developer", capturedUser.getUsername());
        assertEquals("harish@test.com", capturedUser.getEmail());
    }

}
