package steps;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pages.DetalleProducto;
import pages.Header;
import pages.ListadoProductos;

public class CatalogSteps {

    private final Contexto ctx;
    private final Header header = new Header();
    private final ListadoProductos listado = new ListadoProductos();
    private final DetalleProducto detalle = new DetalleProducto();

    public CatalogSteps(Contexto ctx) {
        this.ctx = ctx;
    }

    @When("the user goes to {string} then {string}")
    public void goToCategory(String categoria, String subcategoria) {
        navigateToListing(categoria, subcategoria);
    }

    @When("the user opens the {word} product in the list")
    public void openProduct(String orden) {
        openFromList(orden);
    }

    @When("the user goes to {string} then {string} and adds the {word} available product to the bag")
    public void goToCategoryAndAddProduct(String categoria, String subcategoria, String orden) {
        navigateToListing(categoria, subcategoria);
        addFromList(orden);
    }

    @When("the user searches for {string} and adds the {word} available product to the bag")
    public void searchAndAddProduct(String texto, String orden) {
        header.search(texto);
        addFromList(orden);
    }

    @When("the user attempts to add the product to the bag without selecting a size")
    public void attemptAddWithoutSize() {
        detalle.intentarAgregarSinTalla();
    }

    @Then("the product should not be added to the bag")
    public void productShouldNotBeAdded() {
        assertFalse(detalle.avisoAgregadoVisible(),
            "Apareció el aviso de producto agregado aunque no se eligió talla.");
    }

    // si el listado no aparece repite la navegación una sola vez
    private void navigateToListing(String categoria, String subcategoria) {
        header.goToCategory(categoria, subcategoria);
        if (!listado.hayResultados()) {
            header.goToCategory(categoria, subcategoria);
        }
    }

    private void openFromList(String orden) {
        assertTrue(listado.hayResultados(), "El listado no muestra productos");
        listado.abrirProducto(posicion(orden));
        assertTrue(detalle.estaEnDetalle(), "No se abrió la página de detalle del producto");
    }

    private void addFromList(String orden) {
        openFromList(orden);
        String id = detalle.idProducto();
        detalle.seleccionarPrimeraTalla();
        detalle.agregarALaBolsa();
        ctx.idsAgregados.add(id);
    }

    private static int posicion(String orden) {
        return switch (orden.toLowerCase()) {
            case "first" -> 1;
            case "second" -> 2;
            case "third" -> 3;
            default -> throw new IllegalArgumentException(
                "Orden no soportado: '" + orden + "' (usa first, second o third)");
        };
    }
}
