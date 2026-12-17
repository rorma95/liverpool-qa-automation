Feature: Liverpool purchase flow - negative scenarios

  @cp03 @negative @guest
  Scenario: CP-03 A guest user cannot reach checkout without logging in
    Given the user opens the Liverpool store home page
    And the user has no active session
    When the user goes to "Hombre" then "Botas" and adds the second available product to the bag
    And the user opens the bag
    And the user proceeds to checkout
    Then the login form should be displayed

  @cp04 @negative
  Scenario: CP-04 A product that requires a size cannot be added without selecting one
    Given the bag is empty
    And the user opens the Liverpool store home page
    When the user goes to "Hombre" then "Botas"
    And the user opens the second product in the list
    And the user attempts to add the product to the bag without selecting a size
    Then the product should not be added to the bag
    When the user opens the bag
    Then the bag should contain 0 products