@regression @login
Feature: iMobile login
  As an ICICI customer
  I want to log in to the iMobile app securely
  So that I can access my banking services

  Background:
    Given the iMobile app is launched

  @smoke @sanity @critical
  Scenario: Successful login as a retail customer
    Given I am on the iMobile login screen
    When  I log in as "valid_user"
    Then  I should land on the dashboard screen
    And   the dashboard should welcome user "Rohit"

  @smoke @premier
  Scenario: Successful login as a premier customer
    Given I am on the iMobile login screen
    When  I log in as "premier_user"
    Then  I should land on the dashboard screen

  @negative @validation
  Scenario Outline: Login fails with invalid credentials
    Given I am on the iMobile login screen
    When  I attempt login with user "<userId>" and mpin "<mpin>"
    Then  I should see a login error containing "<error>"

    Examples:
      | userId            | mpin | error      |
      | invalid_user_xxx  | 0001 | invalid    |
      | qa_user_blocked   | 0000 | blocked    |
      |                   | 1234 | required   |
      | qa_user_001       |      | required   |

  @smoke
  Scenario: User can log out from the dashboard
    Given I am on the iMobile login screen
    When  I log in as "valid_user"
    Then  I should land on the dashboard screen
    And   I logout from the dashboard
