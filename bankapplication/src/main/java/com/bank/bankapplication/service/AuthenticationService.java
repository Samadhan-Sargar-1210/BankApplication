package com.bank.bankapplication.service;

import com.bank.bankapplication.dto.Request.LoginRequest;
import com.bank.bankapplication.dto.Response.LoginResponse;
import com.bank.bankapplication.dto.Request.RegistrationRequest;

public interface AuthenticationService {
    String register(RegistrationRequest registrationRequest);
    LoginResponse login(LoginRequest loginRequest);
}
