Feature: Liverpool purchase flow - edge scenarios

  @cp05 @edge
  Scenario: CP-05 Products with and without a size selector are added even when overlays appear
    Given the bag is empty
    And the user opens the Liverpool store home page
    When the user searches for "Xbox Series S" and adds the second available product to the bag
    And the user goes to "Hombre" then "Botas" and adds the second available product to the bag
    And the user opens the bag
    Then the bag should contain 2 products
    And the bag should contain exactly the products added