
package com.bank.bankapplication.service;

import com.bank.bankapplication.dto.Request.CustomerProfileRequest;
import com.bank.bankapplication.dto.Response.CustomerProfileResponse;

public interface CustomerProfileService {

    CustomerProfileResponse createProfile(
            String email,
            CustomerProfileRequest request
    );

    CustomerProfileResponse getProfile(String email);

    CustomerProfileResponse updateProfile(
            String email,
            CustomerProfileRequest request
    );
}
