@ui @regression
Feature: Sign in page

  Scenario: A user signs in
    Given the sign-in page is open
    When the user signs in as "alex"
    Then the page greets "alex"

  @a11y
  Scenario: The sign-in page meets WCAG 2.1 AA
    Given the sign-in page is open
    Then the page has no WCAG 2.1 AA violations
