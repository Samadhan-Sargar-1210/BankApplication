
package com.bank.bankapplication.controller;

import com.bank.bankapplication.dto.Request.CustomerProfileRequest;
import com.bank.bankapplication.dto.Response.CustomerProfileResponse;
import com.bank.bankapplication.service.CustomerProfileService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers/profile")
@RequiredArgsConstructor
public class CustomerProfileController {

    private final CustomerProfileService customerProfileService;

    @PostMapping
    public ResponseEntity<CustomerProfileResponse> createProfile(
            Authentication authentication,
            @Valid @RequestBody CustomerProfileRequest request) {

        CustomerProfileResponse response =
                customerProfileService.createProfile(
                        authentication.getName(), request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<CustomerProfileResponse> getProfile(
            Authentication authentication) {

        CustomerProfileResponse response =
                customerProfileService.getProfile(authentication.getName());

        return ResponseEntity.ok(response);
    }

    @PutMapping
    public ResponseEntity<CustomerProfileResponse> updateProfile(
            Authentication authentication,
            @Valid @RequestBody CustomerProfileRequest request) {

        CustomerProfileResponse response =
                customerProfileService.updateProfile(
                        authentication.getName(), request);

        return ResponseEntity.ok(response);
    }
}
