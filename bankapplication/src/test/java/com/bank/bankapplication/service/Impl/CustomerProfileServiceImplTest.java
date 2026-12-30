
package com.bank.bankapplication.service.Impl;

import com.bank.bankapplication.exception.ProfileAlreadyExistsException;
import com.bank.bankapplication.repository.CustomerProfileRepository;
import com.bank.bankapplication.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.bank.bankapplication.dto.Request.CustomerProfileRequest;
import com.bank.bankapplication.dto.Response.CustomerProfileResponse;
import com.bank.bankapplication.entity.CustomerProfile;
import com.bank.bankapplication.entity.UserRegistration;
import com.bank.bankapplication.exception.ResourceNotFoundException;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerProfileServiceImplTest {

    @Mock
    private CustomerProfileRepository customerProfileRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomerProfileServiceImpl customerProfileService;


    // Tests successful customer profile creation for an existing user.
    @Test
    void createProfile_ShouldReturnProfile_WhenValidRequestIsProvided() {

        // Arrange: Prepare test data
        String email = "test@gmail.com";

        UserRegistration user = UserRegistration.builder()
                .id(1L)
                .email(email)
                .build();

        CustomerProfileRequest request = CustomerProfileRequest.builder()
                .dateOfBirth(LocalDate.of(2000, 5, 15))
                .gender("Male")
                .addressLine1("456 FC Road")
                .addressLine2("Near Deccan")
                .city("Pune")
                .state("Maharashtra")
                .postalCode("411004")
                .country("India")
                .build();

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(customerProfileRepository.existsByUser(user))
                .thenReturn(false);

        when(customerProfileRepository.save(any(CustomerProfile.class)))
                .thenAnswer(invocation -> {
                    CustomerProfile profile = invocation.getArgument(0);
                    profile.setId(1L);
                    return profile;
                });

        // Act: Execute the service method
        CustomerProfileResponse response =
                customerProfileService.createProfile(email, request);

        // Assert: Verify the result
        assertNotNull(response);
        assertEquals(1L, response.getProfileId());
        assertEquals("Pune", response.getCity());
        assertEquals("411004", response.getPostalCode());
        assertEquals("India", response.getCountry());

        verify(userRepository).findByEmail(email);
        verify(customerProfileRepository).existsByUser(user);
        verify(customerProfileRepository).save(any(CustomerProfile.class));
    }


    // Tests that duplicate customer profile creation throws ProfileAlreadyExistsException.
    @Test
    void createProfile_ShouldThrowException_WhenProfileAlreadyExists() {

        // Arrange
        String email = "test@gmail.com";

        UserRegistration user = UserRegistration.builder()
                .id(1L)
                .email(email)
                .build();

        CustomerProfileRequest request = CustomerProfileRequest.builder()
                .dateOfBirth(LocalDate.of(2000, 5, 15))
                .gender("Male")
                .addressLine1("456 FC Road")
                .city("Pune")
                .state("Maharashtra")
                .postalCode("411004")
                .country("India")
                .build();

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(customerProfileRepository.existsByUser(user))
                .thenReturn(true);

        // Act & Assert
        ProfileAlreadyExistsException exception = assertThrows(
                ProfileAlreadyExistsException.class,
                () -> customerProfileService.createProfile(email, request)
        );

        assertEquals("Customer profile already exists", exception.getMessage());

        // Verify
        verify(userRepository).findByEmail(email);
        verify(customerProfileRepository).existsByUser(user);
        verify(customerProfileRepository, never()).save(any(CustomerProfile.class));
    }


    // Tests successful retrieval of an existing customer profile.
    @Test
    void getProfile_ShouldReturnProfile_WhenProfileExists() {

        // Arrange
        String email = "test@gmail.com";

        UserRegistration user = UserRegistration.builder()
                .id(1L)
                .email(email)
                .build();

        CustomerProfile profile = CustomerProfile.builder()
                .id(1L)
                .user(user)
                .dateOfBirth(LocalDate.of(2000, 5, 15))
                .gender("Male")
                .addressLine1("456 FC Road")
                .addressLine2("Near Deccan")
                .city("Pune")
                .state("Maharashtra")
                .postalCode("411004")
                .country("India")
                .build();

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(customerProfileRepository.findByUser(user))
                .thenReturn(Optional.of(profile));

        // Act
        CustomerProfileResponse response =
                customerProfileService.getProfile(email);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getProfileId());
        assertEquals(LocalDate.of(2000, 5, 15), response.getDateOfBirth());
        assertEquals("Male", response.getGender());
        assertEquals("456 FC Road", response.getAddressLine1());
        assertEquals("Pune", response.getCity());
        assertEquals("Maharashtra", response.getState());
        assertEquals("411004", response.getPostalCode());
        assertEquals("India", response.getCountry());

        // Verify
        verify(userRepository).findByEmail(email);
        verify(customerProfileRepository).findByUser(user);
    }

    // Tests that retrieving a non-existent customer profile throws ResourceNotFoundException.
    @Test
    void getProfile_ShouldThrowException_WhenProfileDoesNotExist() {

        String email = "test@gmail.com";

        UserRegistration user = UserRegistration.builder()
                .id(1L)
                .email(email)
                .build();

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(customerProfileRepository.findByUser(user))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> customerProfileService.getProfile(email)
        );

        assertEquals("Customer profile not found", exception.getMessage());

        verify(userRepository).findByEmail(email);
        verify(customerProfileRepository).findByUser(user);
    }


    // Tests that profile retrieval fails when the user does not exist.
    @Test
    void getProfile_ShouldThrowException_WhenUserDoesNotExist() {

        String email = "unknown@gmail.com";

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> customerProfileService.getProfile(email)
        );

        assertEquals("User not found", exception.getMessage());

        verify(userRepository).findByEmail(email);

        verify(customerProfileRepository, never())
                .findByUser(any(UserRegistration.class));
    }

    // Tests that profile creation fails when the user does not exist.
    @Test
    void createProfile_ShouldThrowException_WhenUserDoesNotExist() {

        String email = "unknown@gmail.com";

        CustomerProfileRequest request = CustomerProfileRequest.builder()
                .dateOfBirth(LocalDate.of(2000, 5, 15))
                .gender("Male")
                .addressLine1("456 FC Road")
                .city("Pune")
                .state("Maharashtra")
                .postalCode("411004")
                .country("India")
                .build();

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> customerProfileService.createProfile(email, request)
        );

        assertEquals("User not found", exception.getMessage());

        verify(userRepository).findByEmail(email);

        verify(customerProfileRepository, never())
                .existsByUser(any(UserRegistration.class));

        verify(customerProfileRepository, never())
                .save(any(CustomerProfile.class));
    }

    // Tests successful updating of an existing customer profile.
    @Test
    void updateProfile_ShouldReturnUpdatedProfile_WhenProfileExists() {

        String email = "test@gmail.com";

        UserRegistration user = UserRegistration.builder()
                .id(1L)
                .email(email)
                .build();

        CustomerProfile existingProfile = CustomerProfile.builder()
                .id(1L)
                .user(user)
                .dateOfBirth(LocalDate.of(2000, 5, 15))
                .gender("Male")
                .addressLine1("123 MG Road")
                .city("Mumbai")
                .state("Maharashtra")
                .postalCode("400001")
                .country("India")
                .build();

        CustomerProfileRequest request = CustomerProfileRequest.builder()
                .dateOfBirth(LocalDate.of(2000, 5, 15))
                .gender("Male")
                .addressLine1("456 FC Road")
                .addressLine2("Near Deccan")
                .city("Pune")
                .state("Maharashtra")
                .postalCode("411004")
                .country("India")
                .build();

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(customerProfileRepository.findByUser(user))
                .thenReturn(Optional.of(existingProfile));

        when(customerProfileRepository.save(any(CustomerProfile.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CustomerProfileResponse response =
                customerProfileService.updateProfile(email, request);

        assertNotNull(response);
        assertEquals(1L, response.getProfileId());
        assertEquals("456 FC Road", response.getAddressLine1());
        assertEquals("Near Deccan", response.getAddressLine2());
        assertEquals("Pune", response.getCity());
        assertEquals("411004", response.getPostalCode());
        assertEquals("India", response.getCountry());

        verify(userRepository).findByEmail(email);
        verify(customerProfileRepository).findByUser(user);
        verify(customerProfileRepository).save(existingProfile);
    }


    // Tests that updating a non-existent customer profile throws ResourceNotFoundException.
    @Test
    void updateProfile_ShouldThrowException_WhenProfileDoesNotExist() {

        String email = "test@gmail.com";

        UserRegistration user = UserRegistration.builder()
                .id(1L)
                .email(email)
                .build();

        CustomerProfileRequest request = CustomerProfileRequest.builder()
                .dateOfBirth(LocalDate.of(2000, 5, 15))
                .gender("Male")
                .addressLine1("456 FC Road")
                .city("Pune")
                .state("Maharashtra")
                .postalCode("411004")
                .country("India")
                .build();

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(customerProfileRepository.findByUser(user))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> customerProfileService.updateProfile(email, request)
        );

        assertEquals("Customer profile not found", exception.getMessage());

        verify(userRepository).findByEmail(email);
        verify(customerProfileRepository).findByUser(user);

        verify(customerProfileRepository, never())
                .save(any(CustomerProfile.class));
    }

    // Tests that profile updating fails when the user does not exist.
    @Test
    void updateProfile_ShouldThrowException_WhenUserDoesNotExist() {

        String email = "unknown@gmail.com";

        CustomerProfileRequest request = CustomerProfileRequest.builder()
                .dateOfBirth(LocalDate.of(2000, 5, 15))
                .gender("Male")
                .addressLine1("456 FC Road")
                .city("Pune")
                .state("Maharashtra")
                .postalCode("411004")
                .country("India")
                .build();

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> customerProfileService.updateProfile(email, request)
        );

        assertEquals("User not found", exception.getMessage());

        verify(userRepository).findByEmail(email);

        verify(customerProfileRepository, never())
                .findByUser(any(UserRegistration.class));

        verify(customerProfileRepository, never())
                .save(any(CustomerProfile.class));
    }


}
