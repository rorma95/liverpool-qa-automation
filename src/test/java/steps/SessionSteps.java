package steps;

import static org.junit.jupiter.api.Assertions.assertTrue;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import pages.Header;
import pages.PaginaLogin;
import pages.PaginaPrincipal;

public class SessionSteps {

    private final PaginaPrincipal principal = new PaginaPrincipal();
    private final Header header = new Header();
    private final PaginaLogin login = new PaginaLogin();

    @Given("the user opens the Liverpool store home page")
    public void openHome() {
        principal.abrir();
    }

    @Then("the user session should be active")
    public void sessionShouldBeActive() {
        assertTrue(header.isSessionActive(),
            "La sesión no está activa. Ejecuta utils.PrepararSesion para guardar la sesión en el perfil y reintenta.");
    }

    @Given("the user has no active session")
    public void userHasNoSession() {
        assertTrue(header.isGuest(),
            "Se esperaba modo invitado (botón 'Iniciar sesión' visible), pero el header no lo muestra.");
    }

    @Then("the login form should be displayed")
    public void loginFormDisplayed() {
        assertTrue(login.estaVisible(), "No apareció el formulario de inicio de sesión.");
    }
}