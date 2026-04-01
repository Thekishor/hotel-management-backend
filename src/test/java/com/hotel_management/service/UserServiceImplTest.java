package com.hotel_management.service;

import com.hotel_management.dto.request.UserRequest;
import com.hotel_management.dto.response.UserResponse;
import com.hotel_management.entity.User;
import com.hotel_management.entity.VerificationToken;
import com.hotel_management.exception.BusinessException;
import com.hotel_management.repository.UserRepository;
import com.hotel_management.repository.VerificationTokenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("user service implementation test")
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private EmailService emailService;
    @Mock
    private VerificationTokenRepository verificationTokenRepository;

    @InjectMocks
    private UserServiceImpl userService;

    private UUID userId;
    private String activationToken;
    private String encryptedPassword;
    private UserRequest userRequest;
    private UserResponse userResponse;
    private User savedUser;
    private VerificationToken savedVerificationToken;

    @BeforeEach
    void setInformation() {
        //set user id
        userId = UUID.randomUUID();

        //set user encrypted password
        encryptedPassword = "$2a$10$Xat6n/fRybmZy7sQ/PXyoO.VIndwTKAckEZ7hDMcaVOtgtTHlpb7S";

        //activation token
        activationToken = UUID.randomUUID().toString();

        // user request
        userRequest = UserRequest.builder()
                .firstName("Kishor")
                .lastName("Pandey")
                .email("kishorpandey98@gmail.com")
                .password("Kishor@2233#")
                .phoneNumber("9867543456")
                .build();

        //saved user
        savedUser = User.builder()
                .id(userId)
                .firstName("Kishor")
                .lastName("Pandey")
                .email("kishorpandey98@gmail.com")
                .password(encryptedPassword)
                .phoneNumber("9867543456")
                .build();

        //user response
        userResponse = UserResponse.builder()
                .id(userId)
                .firstName("Kishor")
                .lastName("Pandey")
                .email("kishorpandey98@gmail.com")
                .phoneNumber("9867543456")
                .role(List.of("ROLE_USER"))
                .bookingResponses(null)
                .build();

        //saved verification
        savedVerificationToken = VerificationToken.builder()
                .user(savedUser)
                .activationToken(activationToken)
                .activationTokenExpiry(LocalDateTime.now().plusHours(1))
                .build();
    }

    @Nested
    @DisplayName("create user service test")
    class createUserServiceTests {

        @Test
        @DisplayName("Should register user successfully when valid request exists")
        void shouldRegisterUserSuccessfully() {

            // Failed scenario
            when(userRepository.existsByEmail(userRequest.getEmail()))
                    .thenReturn(true);
            when(userRepository.existsByPhoneNumber(userRequest.getPhoneNumber()))
                    .thenReturn(true);
            assertThrows(BusinessException.class, () -> {
                userService.registerUser(userRequest);
            });

            // Correct scenario
            when(userRepository.existsByEmail(userRequest.getEmail()))
                    .thenReturn(false);
            when(userRepository.existsByPhoneNumber(userRequest.getPhoneNumber()))
                    .thenReturn(false);
            when(passwordEncoder.encode(userRequest.getPassword()))
                    .thenReturn(encryptedPassword);
            when(userRepository.save(any(User.class)))
                    .thenReturn(savedUser);
            when(verificationTokenRepository.save(any(VerificationToken.class)))
                    .thenReturn(savedVerificationToken);
            userResponse = userService.registerUser(userRequest);

            //Then
            assertNotNull(userResponse);
            assertEquals("Kishor", userResponse.getFirstName());
            assertEquals("Pandey", userResponse.getLastName());
            assertEquals(userId, userResponse.getId());

            //Verify
            verify(passwordEncoder, times(1))
                    .encode(userRequest.getPassword());
            verify(userRepository, atLeastOnce())
                    .existsByEmail(userRequest.getEmail());
            verify(userRepository, times(1))
                    .existsByPhoneNumber(userRequest.getPhoneNumber());
            verify(verificationTokenRepository, times(1))
                    .save(any(VerificationToken.class));
            verify(userRepository, times(1))
                    .save(any(User.class));
        }
    }

}