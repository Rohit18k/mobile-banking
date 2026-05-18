package com.icici.imobile.testdata;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Test user model — represents an iMobile customer profile.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class User {
    private String userId;
    private String mpin;
    private String password;
    private String fullName;
    private String mobileNumber;
    private String email;
    private String role;          // RETAIL, PREMIER, CORPORATE
    private String customerId;
    private String debitCardNumber;
}
