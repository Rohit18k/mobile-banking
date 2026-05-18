package com.icici.imobile.testdata;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Beneficiary added to a user's profile for funds transfer.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Beneficiary {
    private String name;
    private String accountNumber;
    private String ifscCode;
    private String bankName;
    private String type;           // WITHIN_ICICI / OTHER_BANK / UPI
    private String upiId;
    private String mobileNumber;
    private String nickname;
}
