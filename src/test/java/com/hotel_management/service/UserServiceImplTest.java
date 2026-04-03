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
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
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

    private List<User> userList;
    private List<UserResponse> userResponseList;
    private String encryptedPassword;
    private UserRequest userRequest;
    private UserResponse userResponse;
    private User savedUser;
    private VerificationToken savedVerificationToken;

    @BeforeEach
    void setInformation() {

        //set user encrypted password
        encryptedPassword = "$2a$12$kQX2/xVUgHLnPSNbsvHjSepacKnM6ijedTeCxaT2ZfklqqYHRejVO";

        //list of users
        userList = List.of(
                User.builder()
                        .id(UUID.fromString("cd1cd960-8ad0-46c8-b31d-86d79a6e4f27"))
                        .firstName("Kishor")
                        .lastName("Pandey")
                        .email("kishorpandey98@gmail.com")
                        .password(encryptedPassword)
                        .phoneNumber("9867543456")
                        .role(List.of("ROLE_ADMIN"))
                        .build(),
                User.builder()
                        .id(UUID.fromString("10159238-2d6d-4202-9296-9f76ec54e089"))
                        .firstName("Radha")
                        .lastName("Karki")
                        .email("radhakarki98@gmail.com")
                        .password(encryptedPassword)
                        .phoneNumber("9865789098")
                        .role(List.of("ROLE_USER"))
                        .build(),
                User.builder()
                        .id(UUID.fromString("8a268678-d270-4984-9fdf-f33d1113e28b"))
                        .firstName("Krishna")
                        .lastName("Pandey")
                        .email("krishnapandey98@gmail.com")
                        .password(encryptedPassword)
                        .phoneNumber("9863245678")
                        .role(List.of("ROLE_USER"))
                        .build()
        );

        //list of user response
        userResponseList = List.of(
                UserResponse.builder()
                        .id(UUID.fromString("cd1cd960-8ad0-46c8-b31d-86d79a6e4f27"))
                        .firstName("Kishor")
                        .lastName("Pandey")
                        .email("kishorpandey98@gmail.com")
                        .phoneNumber("9867543456")
                        .role(List.of("ROLE_ADMIN"))
                        .bookingResponses(null)
                        .build(),
                UserResponse.builder()
                        .id(UUID.fromString("10159238-2d6d-4202-9296-9f76ec54e089"))
                        .firstName("Radha")
                        .lastName("Karki")
                        .email("radhakarki98@gmail.com")
                        .phoneNumber("9865789098")
                        .role(List.of("ROLE_USER"))
                        .bookingResponses(null)
                        .build(),
                UserResponse.builder()
                        .id(UUID.fromString("8a268678-d270-4984-9fdf-f33d1113e28b"))
                        .firstName("Krishna")
                        .lastName("Pandey")
                        .email("krishnapandey98@gmail.com")
                        .phoneNumber("9863245678")
                        .role(List.of("ROLE_USER"))
                        .bookingResponses(null)
                        .build()
        );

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
                .id(UUID.fromString("7745c36f-c826-4a74-9ef9-c27f5ec891b8"))
                .firstName("Kishor")
                .lastName("Pandey")
                .email("kishorpandey98@gmail.com")
                .password(encryptedPassword)
                .phoneNumber("9867543456")
                .build();

        //user response
        userResponse = UserResponse.builder()
                .id(UUID.fromString("7745c36f-c826-4a74-9ef9-c27f5ec891b8"))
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
                .activationToken(UUID.randomUUID().toString())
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
            assertEquals(encryptedPassword, savedUser.getPassword());
            assertEquals(UUID.fromString("7745c36f-c826-4a74-9ef9-c27f5ec891b8"), userResponse.getId());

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

        @Test
        @DisplayName("Get all users")
        void shouldReturnAllUserSuccessfully() {

            Pageable pageable =
                    PageRequest.of(0, 5);
            //when
            when(userRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(
                    new PageImpl<>(userList)
            );

            userResponseList = userService.getAllUsers(pageable,
                    List.of("ROLE_USER"), "", "Pandey", null, null);

            //then
            assertNotNull(userResponseList);
            assertEquals(3, userResponseList.size());
            assertEquals("Kishor", userResponseList.get(0).getFirstName());
            assertEquals("Pandey", userResponseList.get(0).getLastName());
            assertEquals(List.of("ROLE_ADMIN"), userResponseList.get(0).getRole());
            assertEquals("Radha", userResponseList.get(1).getFirstName());
            assertEquals("Karki", userResponseList.get(1).getLastName());
            assertEquals(List.of("ROLE_USER"), userResponseList.get(1).getRole());
            assertEquals("Krishna", userResponseList.get(2).getFirstName());
            assertNotEquals(List.of("ROLE_ADMIN"), userResponseList.get(2).getRole());
            assertNotEquals(List.of("ROLE_USER"), userResponseList.get(0).getRole());
            assertNotEquals(UUID.fromString("cd1cd960-8ad0-46c8-b31d-86d79a6e4f27"), userResponseList.get(2).getId());
            assertNotEquals(UUID.fromString("cd1cd960-8ad0-46c8-b31d-86d79a6e4f27"), userResponseList.get(1).getId());

            //verify
            verify(userRepository, times(1)).findAll(any(Specification.class), any(Pageable.class));
        }

        @Test
        @DisplayName("Delete user")
        void shouldUserDeletedSuccessfully() {

            //when
            when(userRepository.findById(UUID.fromString("7745c36f-c826-4a74-9ef9-c27f5ec891b8")))
                    .thenReturn(Optional.of(savedUser));
            boolean isDeleted = userService.deleteUser(UUID.fromString("7745c36f-c826-4a74-9ef9-c27f5ec891b8"));

            assertEquals(isDeleted, true);

            verify(userRepository, times(1)).findById(UUID.fromString("7745c36f-c826-4a74-9ef9-c27f5ec891b8"));
        }
    }

}