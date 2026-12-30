
package com.bank.bankapplication.service.Impl;

import com.bank.bankapplication.dto.Request.CustomerProfileRequest;
import com.bank.bankapplication.dto.Response.CustomerProfileResponse;
import com.bank.bankapplication.entity.CustomerProfile;
import com.bank.bankapplication.entity.UserRegistration;
import com.bank.bankapplication.exception.ResourceNotFoundException;
import com.bank.bankapplication.exception.ProfileAlreadyExistsException;
import com.bank.bankapplication.repository.CustomerProfileRepository;
import com.bank.bankapplication.repository.UserRepository;
import com.bank.bankapplication.service.CustomerProfileService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomerProfileServiceImpl implements CustomerProfileService {

    private final CustomerProfileRepository customerProfileRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public CustomerProfileResponse createProfile(
            String email,
            CustomerProfileRequest request) {

        UserRegistration user = findUserByEmail(email);

        if (customerProfileRepository.existsByUser(user)) {
            throw new ProfileAlreadyExistsException(
                    "Customer profile already exists");
        }

        CustomerProfile profile = CustomerProfile.builder()
                .user(user)
                .dateOfBirth(request.getDateOfBirth())
                .gender(request.getGender())
                .addressLine1(request.getAddressLine1())
                .addressLine2(request.getAddressLine2())
                .city(request.getCity())
                .state(request.getState())
                .postalCode(request.getPostalCode())
                .country(request.getCountry())
                .build();

        CustomerProfile savedProfile =
                customerProfileRepository.save(profile);

        return mapToResponse(savedProfile);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerProfileResponse getProfile(String email) {

        UserRegistration user = findUserByEmail(email);

        CustomerProfile profile = customerProfileRepository
                .findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer profile not found"));

        return mapToResponse(profile);
    }

    @Override
    @Transactional
    public CustomerProfileResponse updateProfile(
            String email,
            CustomerProfileRequest request) {

        UserRegistration user = findUserByEmail(email);

        CustomerProfile profile = customerProfileRepository
                .findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer profile not found"));

        profile.setDateOfBirth(request.getDateOfBirth());
        profile.setGender(request.getGender());
        profile.setAddressLine1(request.getAddressLine1());
        profile.setAddressLine2(request.getAddressLine2());
        profile.setCity(request.getCity());
        profile.setState(request.getState());
        profile.setPostalCode(request.getPostalCode());
        profile.setCountry(request.getCountry());

        CustomerProfile updatedProfile =
                customerProfileRepository.save(profile);

        return mapToResponse(updatedProfile);
    }

    private UserRegistration findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found"));
    }

    private CustomerProfileResponse mapToResponse(
            CustomerProfile profile) {

        return CustomerProfileResponse.builder()
                .profileId(profile.getId())
                .dateOfBirth(profile.getDateOfBirth())
                .gender(profile.getGender())
                .addressLine1(profile.getAddressLine1())
                .addressLine2(profile.getAddressLine2())
                .city(profile.getCity())
                .state(profile.getState())
                .postalCode(profile.getPostalCode())
                .country(profile.getCountry())
                .build();
    }
}
