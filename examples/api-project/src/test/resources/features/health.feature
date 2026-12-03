@api @regression
Feature: Service health

  Scenario: A healthy service responds successfully
    When the client requests "/health"
    Then the response status is 200
    And the response body is "healthy"

  @smoke
  Scenario: An unknown path is reported as not found
    When the client requests "/does-not-exist"
    Then the response status is 404
