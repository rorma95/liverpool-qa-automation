package steps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pages.LineaBolsa;
import pages.PaginaBolsa;
import pages.PaginaCheckout;

public class BagSteps {

    private final Contexto ctx;
    private final PaginaBolsa bolsa = new PaginaBolsa();
    private final PaginaCheckout checkout = new PaginaCheckout();

    public BagSteps(Contexto ctx) {
        this.ctx = ctx;
    }

    @Given("the bag is empty")
    public void bagIsEmpty() {
        bolsa.vaciar();
    }

    @When("the user opens the bag")
    public void openBag() {
        bolsa.abrir();
    }

    @Then("the bag should contain {int} product(s)")
    public void bagShouldContain(int esperados) {
        assertTrue(bolsa.esperarLineas(esperados),
            "La bolsa debía tener " + esperados + " producto(s) y tiene " + bolsa.contarLineas());
    }

    @Then("the bag should contain exactly the products added")
    public void bagShouldContainExactlyTheAddedProducts() {
        List<String> enBolsa = bolsa.lineas().stream().map(LineaBolsa::idProducto).sorted().toList();
        List<String> agregados = ctx.idsAgregados.stream().sorted().toList();
        assertEquals(agregados, enBolsa, "Los productos de la bolsa no coinciden con los que se agregaron");
    }

    @Then("the bag summary should be consistent with the line prices")
    public void summaryConsistent() {
        List<LineaBolsa> lineas = bolsa.lineas();
        BigDecimal sumaLineas = lineas.stream()
            .map(l -> l.precio().multiply(BigDecimal.valueOf(l.cantidad())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal esperado = bolsa.subtotal().subtract(bolsa.descuento());
        assertEquals(0, esperado.compareTo(sumaLineas),
            "Subtotal - Descuento = " + esperado + ", pero las líneas suman " + sumaLineas + ". Líneas: " + lineas);
    }

    @Then("the buy now button should be available in the bag")
    public void buyNowButtonShouldBeAvailable() {
        assertTrue(bolsa.botonComprarDisponible(), "El botón Comprar no está disponible en la bolsa");
    }

    @When("the user proceeds to checkout")
    public void proceedToCheckout() {
        bolsa.irAComprar();
    }

    @Then("the checkout page should be displayed")
    public void checkoutPageDisplayed() {
        assertTrue(checkout.estaCargada(), "No se redirigió a la página de checkout (/oneCheckout)");
    }
}
