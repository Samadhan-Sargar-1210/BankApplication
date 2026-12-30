
package com.bank.bankapplication.controller;

import com.bank.bankapplication.config.JwtAuthenticationFilter;
import com.bank.bankapplication.config.JwtService;
import com.bank.bankapplication.config.SecurityConfig;
import com.bank.bankapplication.dto.Request.CustomerProfileRequest;
import com.bank.bankapplication.dto.Response.CustomerProfileResponse;
import com.bank.bankapplication.exception.GlobalExceptionHandler;
import com.bank.bankapplication.exception.ProfileAlreadyExistsException;
import com.bank.bankapplication.exception.ResourceNotFoundException;
import com.bank.bankapplication.service.CustomerProfileService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerProfileController.class)
@Import({
        SecurityConfig.class,
        JwtAuthenticationFilter.class,
        GlobalExceptionHandler.class
})
class CustomerProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomerProfileService customerProfileService;

    @MockitoBean
    private JwtService jwtService;

    private final String email = "test@gmail.com";

    private final String validRequest = """
            {
                "dateOfBirth": "2000-05-15",
                "gender": "Male",
                "addressLine1": "456 FC Road",
                "addressLine2": "Near Deccan",
                "city": "Pune",
                "state": "Maharashtra",
                "postalCode": "411004",
                "country": "India"
            }
            """;

    private CustomerProfileResponse getProfileResponse() {
        return CustomerProfileResponse.builder()
                .profileId(1L)
                .dateOfBirth(LocalDate.of(2000, 5, 15))
                .gender("Male")
                .addressLine1("456 FC Road")
                .addressLine2("Near Deccan")
                .city("Pune")
                .state("Maharashtra")
                .postalCode("411004")
                .country("India")
                .build();
    }

    // Tests successful profile creation and verifies HTTP 201 response.
    @Test
    @WithMockUser(username = "test@gmail.com")
    void createProfile_ShouldReturn201_WhenRequestIsValid() throws Exception {

        when(customerProfileService.createProfile(
                eq(email), any(CustomerProfileRequest.class)))
                .thenReturn(getProfileResponse());

        mockMvc.perform(post("/api/customers/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.profileId").value(1))
                .andExpect(jsonPath("$.city").value("Pune"))
                .andExpect(jsonPath("$.postalCode").value("411004"));

        verify(customerProfileService)
                .createProfile(eq(email), any(CustomerProfileRequest.class));
    }

    // Tests successful profile retrieval and verifies HTTP 200 response.
    @Test
    @WithMockUser(username = "test@gmail.com")
    void getProfile_ShouldReturn200_WhenProfileExists() throws Exception {

        when(customerProfileService.getProfile(email))
                .thenReturn(getProfileResponse());

        mockMvc.perform(get("/api/customers/profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.profileId").value(1))
                .andExpect(jsonPath("$.city").value("Pune"))
                .andExpect(jsonPath("$.country").value("India"));

        verify(customerProfileService).getProfile(email);
    }

    // Tests successful profile updating and verifies HTTP 200 response.
    @Test
    @WithMockUser(username = "test@gmail.com")
    void updateProfile_ShouldReturn200_WhenRequestIsValid() throws Exception {

        when(customerProfileService.updateProfile(
                eq(email), any(CustomerProfileRequest.class)))
                .thenReturn(getProfileResponse());

        mockMvc.perform(put("/api/customers/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.profileId").value(1))
                .andExpect(jsonPath("$.addressLine1").value("456 FC Road"))
                .andExpect(jsonPath("$.postalCode").value("411004"));

        verify(customerProfileService)
                .updateProfile(eq(email), any(CustomerProfileRequest.class));
    }

    // Tests request validation when the postal code contains fewer than six digits.
    @Test
    @WithMockUser(username = "test@gmail.com")
    void updateProfile_ShouldReturn400_WhenPostalCodeIsInvalid() throws Exception {

        String invalidRequest = validRequest.replace("411004", "41100");

        mockMvc.perform(put("/api/customers/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Failed"))
                .andExpect(jsonPath("$.message.postalCode")
                        .value("Postal code must contain exactly 6 digits"));

        verify(customerProfileService, never())
                .updateProfile(anyString(), any(CustomerProfileRequest.class));
    }

    // Tests request validation when required customer profile fields are missing.
    @Test
    @WithMockUser(username = "test@gmail.com")
    void createProfile_ShouldReturn400_WhenRequiredFieldsAreMissing() throws Exception {

        String incompleteRequest = """
                {
                    "gender": "Male"
                }
                """;

        mockMvc.perform(post("/api/customers/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(incompleteRequest))
                .andExpect(status().isBadRequest());

        verify(customerProfileService, never())
                .createProfile(anyString(), any(CustomerProfileRequest.class));
    }

    // Tests that duplicate profile creation returns HTTP 409 Conflict.
    @Test
    @WithMockUser(username = "test@gmail.com")
    void createProfile_ShouldReturn409_WhenProfileAlreadyExists() throws Exception {

        when(customerProfileService.createProfile(
                eq(email), any(CustomerProfileRequest.class)))
                .thenThrow(new ProfileAlreadyExistsException(
                        "Customer profile already exists"));

        mockMvc.perform(post("/api/customers/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("Customer profile already exists"));

        verify(customerProfileService)
                .createProfile(eq(email), any(CustomerProfileRequest.class));
    }

    // Tests that retrieving a missing profile returns HTTP 404 Not Found.
    @Test
    @WithMockUser(username = "test@gmail.com")
    void getProfile_ShouldReturn404_WhenProfileDoesNotExist() throws Exception {

        when(customerProfileService.getProfile(email))
                .thenThrow(new ResourceNotFoundException(
                        "Customer profile not found"));

        mockMvc.perform(get("/api/customers/profile"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Customer profile not found"));

        verify(customerProfileService).getProfile(email);
    }

    // Tests that requests without authentication return HTTP 401 Unauthorized.
    @Test
    void getProfile_ShouldReturn401_WhenUserIsNotAuthenticated() throws Exception {

        mockMvc.perform(get("/api/customers/profile"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(customerProfileService);
    }
}
