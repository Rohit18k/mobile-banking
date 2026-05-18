@regression @transactions @funds_transfer
Feature: Funds Transfer
  As a logged-in iMobile customer
  I want to transfer money to beneficiaries
  So that I can pay people quickly and securely

  Background:
    Given the iMobile app is launched
    And I am logged in as "valid_user"

  @smoke @sanity @critical @within_icici
  Scenario: Successful within-ICICI transfer
    When I navigate to Funds Transfer
    And  I select transfer type "WITHIN_ICICI"
    And  I select beneficiary "icici_beneficiary"
    And  I enter transfer amount "1000"
    And  I enter transfer remarks "Lunch share"
    And  I confirm the transfer
    And  I submit OTP from configuration
    Then the transfer should complete successfully

  @sanity @other_bank
  Scenario: Successful NEFT transfer to another bank
    When I navigate to Funds Transfer
    And  I select transfer type "OTHER_BANK"
    And  I select beneficiary "other_bank_beneficiary"
    And  I enter transfer amount "5000"
    And  I enter transfer remarks "Rent"
    And  I confirm the transfer
    And  I submit OTP from configuration
    Then the transfer should complete successfully

  @upi
  Scenario: Successful UPI transfer
    When I navigate to Funds Transfer
    And  I select transfer type "UPI"
    And  I select beneficiary "upi_beneficiary"
    And  I enter transfer amount "250"
    And  I confirm the transfer
    And  I submit OTP from configuration
    Then the transfer should complete successfully

  @validation @negative
  Scenario Outline: Reject invalid transfer amounts
    When I navigate to Funds Transfer
    And  I select transfer type "WITHIN_ICICI"
    And  I select beneficiary "icici_beneficiary"
    And  I enter transfer amount "<amount>"
    And  I confirm the transfer
    Then I should see a transfer error containing "<error>"

    Examples:
      | amount  | error           |
      | 0       | minimum         |
      | -100    | invalid         |
      | 9999999 | exceeds limit   |
