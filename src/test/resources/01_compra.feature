Feature: Liverpool purchase flow with an authenticated session

  @cp01 @e2e
  Scenario: CP-01 Complete purchase flow up to checkout
    Given the bag is empty
    And the user opens the Liverpool store home page
    And the user session should be active
    When the user goes to "Hombre" then "Botas" and adds the second available product to the bag
    And the user goes to "Hombre" then "Mocasines de Hombre" and adds the first available product to the bag
    And the user goes to "Belleza" then "Perfumes Hombre" and adds the first available product to the bag
    And the user searches for "Computadora Lenovo" and adds the first available product to the bag
    And the user searches for "Pantalla Sony" and adds the first available product to the bag
    And the user searches for "Xbox Series S" and adds the first available product to the bag
    And the user opens the bag
    Then the bag should contain 6 products
    And the bag should contain exactly the products added
    When the user proceeds to checkout
    Then the checkout page should be displayed

  @cp02
  Scenario: CP-02 Bag consistency with products from different categories
    Given the bag is empty
    And the user opens the Liverpool store home page
    And the user session should be active
    When the user goes to "Hombre" then "Botas" and adds the first available product to the bag
    And the user goes to "Hombre" then "Mocasines de Hombre" and adds the first available product to the bag
    And the user opens the bag
    Then the bag should contain 2 products
    And the bag should contain exactly the products added
    And the bag summary should be consistent with the line prices
    And the buy now button should be available in the bag