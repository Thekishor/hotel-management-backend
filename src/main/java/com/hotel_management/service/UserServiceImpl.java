package com.hotel_management.service;

import com.hotel_management.dto.request.*;
import com.hotel_management.dto.response.AuthResponse;
import com.hotel_management.dto.response.UserResponse;
import com.hotel_management.entity.User;
import com.hotel_management.exception.BusinessException;
import com.hotel_management.exception.ErrorCode;
import com.hotel_management.repository.UserRepository;
import com.hotel_management.security.CustomUserDetails;
import com.hotel_management.security.CustomUserDetailsService;
import com.hotel_management.entity.Mapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final CustomUserDetailsService customUserDetailsService;

    private static final String TOKEN_TYPE = "Bearer";

    @Override
    @Transactional
    public UserResponse registerUser(UserRequest request) {
        checkUserEmail(request.getEmail());
        checkUserPhoneNumber(request.getPhoneNumber());

        User user = Mapper.mapUserRequestToUserEntity(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        User savedUser = userRepository.save(user);
        return Mapper.mapUserEntityToUserResponse(savedUser);
    }

    @Override
    public AuthResponse loginUser(AuthRequest request) {

        final Authentication authenticate = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword())
        );

        CustomUserDetails customUserDetails =
                (CustomUserDetails) authenticate.getPrincipal();

        if (customUserDetails == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        final String token =
                this.jwtService.generateAccessToken(customUserDetails.getUsername());
        final String refreshToken =
                this.jwtService.generateRefreshToken(customUserDetails.getUsername());

        return AuthResponse.builder()
                .accessToken(token)
                .refreshToken(refreshToken)
                .tokenType(TOKEN_TYPE)
                .build();
    }

    @Override
    public List<UserResponse> getAllUsers() {
        List<User> users = userRepository.findAll();
        return users.stream().map(Mapper::mapUserEntityToUserResponse).toList();
    }

    @Override
    public UserResponse getUserBookingHistory(UUID userId) {
        User user = userRepository.findById(userId).orElseThrow(() ->
                new BusinessException(ErrorCode.USER_NOT_FOUND));
        return Mapper
                .mapUserEntityToUserResponsePlusUserBookingAndRoom(user);
    }

    @Override
    @Transactional
    public boolean deleteUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        userRepository.delete(user);
        return true;
    }

    @Override
    public UserResponse getUserById(UUID userId) {
        User user = userRepository.findById(userId).orElseThrow(() ->
                new BusinessException(ErrorCode.USER_NOT_FOUND));
        return Mapper.mapUserEntityToUserResponse(user);
    }

    @Override
    public UserResponse getLoggedInUser() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        return Mapper.mapUserEntityToUserResponse(user);
    }

    @Override
    public AuthResponse refreshToken(RefreshRequest refreshRequest) {
        final String accessToken =
                jwtService.refreshAccessToken(refreshRequest.getRefreshToken());
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshRequest.getRefreshToken())
                .tokenType(TOKEN_TYPE)
                .build();
    }

    @Override
    @Transactional
    public void updateProfileInfo(ProfileUpdateRequest request, UUID userId) {
        final User user = this.userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        Mapper.mergeUserInfo(user, request);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void changePassword(ChangedPasswordRequest request) {
        UserResponse userResponse = getLoggedInUser();
        if (!request.getNewPassword().equals(request.getConfirmNewPassword())) {
            throw new BusinessException(ErrorCode.CHANGE_PASSWORD_MISMATCH);
        }

        final User user = userRepository.findById(userResponse.getId())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        if (!this.passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BusinessException(ErrorCode.INVALID_CURRENT_PASSWORD);
        }

        if (request.getNewPassword().equals(request.getCurrentPassword())) {
            throw new BusinessException(ErrorCode.PASSWORD_MISMATCH);
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    private void checkUserEmail(String email) {
        final boolean existsEmail = this.userRepository.existsByEmail(email);
        if (existsEmail) {
            throw new BusinessException(ErrorCode.EMAIL_ALREADY_EXISTS);
        }
    }

    private void checkUserPhoneNumber(String phoneNumber) {
        final boolean existsByPhone = this.userRepository.existsByPhoneNumber(phoneNumber);
        if (existsByPhone) {
            throw new BusinessException(ErrorCode.PHONE_ALREADY_EXISTS);
        }
    }
}
