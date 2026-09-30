package com.hotel_management.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotel_management.dto.record.AuthResult;
import com.hotel_management.dto.request.*;
import com.hotel_management.dto.response.UserResponse;
import com.hotel_management.entity.PasswordResetToken;
import com.hotel_management.entity.User;
import com.hotel_management.entity.VerificationToken;
import com.hotel_management.exception.BusinessException;
import com.hotel_management.exception.ErrorCode;
import com.hotel_management.mapper.UserMapper;
import com.hotel_management.repository.JwtTokenRepository;
import com.hotel_management.repository.PasswordResetTokenRepository;
import com.hotel_management.repository.UserRepository;
import com.hotel_management.repository.VerificationTokenRepository;
import com.hotel_management.security.CustomUserDetails;
import com.hotel_management.specification.UserSpecification;
import com.hotel_management.utils.TokenGenerator;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    @Value("${app.security.backend_url}")
    private String url;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final EmailService emailService;
    private final JwtTokenRepository jwtTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final VerificationTokenRepository verificationTokenRepository;
    private final BruteForceProtectionService bruteForceProtectionService;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    private static final String NOT_FOUND_USER_KEY = "USER_NOT_FOUND:";
    private static final long BLOCK_TIME = TimeUnit.MINUTES.toMinutes(20);

    @Override
    @Transactional
    public UserResponse registerUser(UserRequest request) {
        checkUserEmail(request.getEmail());
        checkUserPhoneNumber(request.getPhoneNumber());

        User user = UserMapper.mapUserRequestToUserEntity(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        User savedUser = userRepository.save(user);
        log.info("User registered successfully {}", savedUser);
        saveVerificationToken(savedUser);
        return UserMapper.mapUserEntityToUserResponse(savedUser);
    }

    private void saveVerificationToken(User savedUser) {
        final String token = TokenGenerator.generateToken();
        VerificationToken verificationToken = VerificationToken.builder()
                .user(savedUser)
                .activationToken(token)
                .activationTokenExpiry(LocalDateTime.now().plusHours(1))
                .build();
        verificationTokenRepository.save(verificationToken);
        String emailVerificationLink = url + "/verify-email?token=" + token;
        try {
            emailService.sendEmailVerification(
                    savedUser.getEmail(),
                    savedUser.getFullName(),
                    emailVerificationLink
            );
        } catch (MessagingException exception) {
            log.error(exception.getMessage());
        }
    }

    @Override
    public AuthResult loginUser(AuthRequest request) {

        if (bruteForceProtectionService.isBlocked(request.getEmail())) {
            log.warn("Account temporary locked");
            throw new BusinessException(ErrorCode.ACCOUNT_TEMPORARILY_LOCKED);
        }

        if (isExists(request.getEmail())) {
            throw new BusinessException(ErrorCode.BAD_CREDENTIALS);
        }

        User user = userRepository.findByEmail(request.getEmail())
                .orElse(null);

        if (user == null) {
            String userKey = NOT_FOUND_USER_KEY + request.getEmail();
            redisTemplate.opsForValue()
                    .set(userKey, "user not found", BLOCK_TIME, TimeUnit.MINUTES);
            throw new BusinessException(ErrorCode.BAD_CREDENTIALS);
        }

        if (!isEmailVerified(request.getEmail())) {
            throw new BusinessException(ErrorCode.EMAIL_UNVERIFIED);
        }

        if (!isAccountActive(user.getEmail())) {
            throw new BusinessException(ErrorCode.INACTIVE_ACCOUNT);
        }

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

        final String accessToken =
                this.jwtService.generateAccessToken(customUserDetails.getUsername());
        final String refreshToken =
                this.jwtService.generateRefreshToken(customUserDetails.getUsername());

        jwtTokenRepository.storeToken(
                customUserDetails.getUsername(),
                accessToken,
                refreshToken
        );

        return new AuthResult(accessToken, refreshToken,
                UserResponse.builder()
                        .id(user.getId())
                        .fullName(user.getFullName())
                        .email(user.getEmail())
                        .role(user.getRole())
                        .build());
    }

    private boolean isExists(String email) {
        String userKey = NOT_FOUND_USER_KEY + email;
        return Boolean.TRUE.equals(redisTemplate.hasKey(userKey));
    }

    @Override
    public List<UserResponse> getAllUsers(
            Pageable pageable,
            List<String> roles, String fullName, Date createdDate, Date lastModifiedDate
    ) {
        Specification<User> userSpecification = UserSpecification
                .getSpecification(roles, fullName, createdDate, lastModifiedDate);

        log.info("User information: {}", userSpecification);

        return userRepository.findAll(userSpecification, pageable).getContent()
                .stream().map(UserMapper::mapUserEntityToUserResponse).toList();
    }

    @Override
    public UserResponse getUserBookingHistory(UUID userId) {
        User user = userRepository.findById(userId).orElseThrow(() ->
                new BusinessException(ErrorCode.USER_NOT_FOUND));
        return UserMapper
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
        return UserMapper.mapUserEntityToUserResponse(user);
    }

    @Override
    public UserResponse findByEmail(String email) {
        return UserMapper.mapUserEntityToUserResponse(
                userRepository.findByEmail(email).orElseThrow(() ->
                        new BusinessException(ErrorCode.USER_NOT_FOUND))
        );
    }

    @Override
    public UserResponse getLoggedInUser() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        return UserMapper.mapUserEntityToUserResponse(user);
    }

    @Override
    public AuthResult refreshToken(RefreshRequest refreshRequest) {
        final String accessToken =
                jwtService.refreshAccessToken(refreshRequest.getRefreshToken());
        String email = jwtService.extractUserName(accessToken);
        UserResponse userResponse = findByEmail(email);
        return new AuthResult(
                accessToken,
                refreshRequest.getRefreshToken(),
                userResponse
        );
    }

    @Override
    @Transactional
    public void updateProfileInfo(ProfileUpdateRequest request, UUID userId) {
        final User user = this.userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        UserMapper.mergeUserInfo(user, request);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void changePassword(ChangedPasswordRequest request) {
        UserResponse userResponse = getLoggedInUser();
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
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

    @Override
    @Transactional
    public boolean activatedProfile(String token) {
        if (token == null || token.isEmpty()) {
            log.warn("Activation token should not be null or empty");
            throw new BusinessException(ErrorCode.ACTIVATION_TOKEN);
        }
        VerificationToken verificationToken =
                verificationTokenRepository.findByActivationToken(token);

        User user = userRepository.findById(verificationToken.getUser().getId())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        if (verificationToken.getActivationTokenExpiry().isAfter(LocalDateTime.now())) {
            user.setIsActive(true);
            user.setIsEmailVerified(true);
            userRepository.save(user);
            verificationTokenRepository.delete(verificationToken);
            return true;
        } else {
            verificationTokenRepository.delete(verificationToken);
            userRepository.delete(user);

            // again send verification link to the user to verify email
            saveVerificationToken(user);
            return false;
        }
    }

    @Override
    public List<UserResponse> isEmailVerified(PageRequest pageRequest) {
        List<User> users = userRepository.findAll(pageRequest).stream()
                .filter(User::getIsEmailVerified).toList();
        return users.stream().map(UserMapper::mapUserEntityToUserResponse).toList();
    }

    @Override
    public void generateResetPasswordToken(String email) {

        if (bruteForceProtectionService.isBlocked(email)) {
            log.error("Temporary blocked");
            throw new BusinessException(ErrorCode.ACCOUNT_TEMPORARILY_LOCKED);
        }

        if (isExists(email)) {
            throw new BusinessException(ErrorCode.BAD_CREDENTIALS);
        }

        final String token = TokenGenerator.generateToken();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));



        PasswordResetToken passwordResetToken = PasswordResetToken.builder()
                .user(user)
                .token(token)
                .tokenExpiry(LocalDateTime.now().plusHours(1))
                .build();
        PasswordResetToken savedPasswordResetToken =
                passwordResetTokenRepository.save(passwordResetToken);
        String passwordRestLink = url + "/save-password?token="
                + savedPasswordResetToken.getToken();
        emailService.sendResetPasswordLink(
                user.getEmail(),
                user.getFullName(),
                passwordRestLink
        );
    }

    @Override
    @Transactional
    public boolean validateResetPasswordToken(
            String token,
            ResetPasswordRequest resetPasswordRequest
    ) {
        if (token == null || token.isEmpty()) {
            log.warn("Password reset token should not be null or empty");
            throw new BusinessException(ErrorCode.PASSWORD_RESET_TOKEN);
        }
        PasswordResetToken passwordResetToken = passwordResetTokenRepository.findByToken(token)
                .orElseThrow(() -> new BusinessException(ErrorCode.PASSWORD_RESET_TOKEN));
        User user = userRepository.findById(passwordResetToken.getUser().getId())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        if (passwordResetToken.getTokenExpiry().isAfter(LocalDateTime.now())) {
            if (!resetPasswordRequest.getNewPassword().equals(resetPasswordRequest.getConfirmPassword())) {
                throw new BusinessException(ErrorCode.MISMATCH_PASSWORD);
            }
            user.setPassword(passwordEncoder.encode(resetPasswordRequest.getNewPassword()));
            userRepository.save(user);
            passwordResetTokenRepository.delete(passwordResetToken);
            return true;
        }
        return false;
    }

    @Override
    public void logout() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null) {
            log.error(String.valueOf(ErrorCode.USER_NOT_FOUND));
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        jwtTokenRepository.removeAllTokens(authentication.getName());
    }

    private boolean isAccountActive(String email) {
        return userRepository.findByEmail(email)
                .map(User::getIsActive).orElse(false);
    }

    private boolean isEmailVerified(String email) {
        return userRepository.findByEmail(email)
                .map(User::getIsEmailVerified).orElse(false);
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
