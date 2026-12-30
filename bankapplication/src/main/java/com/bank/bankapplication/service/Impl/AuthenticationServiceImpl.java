
package com.bank.bankapplication.service.Impl;

import com.bank.bankapplication.config.JwtService;
import com.bank.bankapplication.dto.Request.LoginRequest;
import com.bank.bankapplication.dto.Response.LoginResponse;
import com.bank.bankapplication.dto.Request.RegistrationRequest;
import com.bank.bankapplication.entity.UserRegistration;
import com.bank.bankapplication.exception.EmailAlreadyRegisteredException;
import com.bank.bankapplication.exception.MobileNumberAlreadyRegisteredException;
import com.bank.bankapplication.repository.UserRepository;
import com.bank.bankapplication.service.AuthenticationService;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthenticationServiceImpl implements AuthenticationService {

    private static final String DEFAULT_ROLE = "ROLE_CUSTOMER";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthenticationServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    @Transactional
    public String register(RegistrationRequest registrationRequest) {

        String email = registrationRequest.getEmail()
                .trim()
                .toLowerCase();

        String mobileNumber = registrationRequest.getMobileNumber()
                .trim();

        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyRegisteredException(
                    "Email already registered"
            );
        }

        if (userRepository.existsByMobileNumber(mobileNumber)) {
            throw new MobileNumberAlreadyRegisteredException(
                    "Mobile number already registered"
            );
        }

        String encodedPassword = passwordEncoder.encode(
                registrationRequest.getPassword()
        );

        UserRegistration userRegistration = UserRegistration.builder()
                .firstName(registrationRequest.getFirstName().trim())
                .lastName(registrationRequest.getLastName().trim())
                .email(email)
                .mobileNumber(mobileNumber)
                .password(encodedPassword)
                .status("ACTIVE")
                .role(DEFAULT_ROLE)
                .build();

        userRepository.save(userRegistration);

        return "User registered successfully";
    }

    @Override
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest loginRequest) {

        String email = loginRequest.getEmail()
                .trim()
                .toLowerCase();

        UserRegistration user = userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Invalid email or password")
                );

        if (!passwordEncoder.matches(
                loginRequest.getPassword(),
                user.getPassword())) {

            throw new RuntimeException("Invalid email or password");
        }

        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            throw new RuntimeException("User account is not active");
        }

        String token = jwtService.generateToken(
                user.getEmail(),
                user.getRole()
        );

        return LoginResponse.builder()
                .message("Login successful")
                .userId(user.getId())
                .email(user.getEmail())
                .role(user.getRole())
                .token(token)
                .build();
    }
}
