package steps;

import java.nio.file.Files;
import java.nio.file.Path;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import pages.BasePage;

public class Hooks {

    @Before
    public void abrirNavegador(Scenario scenario) {
        boolean conSesion = !scenario.getSourceTagNames().contains("@guest");   // sin sesin/ incógnito
        BasePage.startBrowser(conSesion);
    }

    @After
    public void cerrarNavegador(Scenario scenario) {
        try {
            if (scenario.isFailed() && BasePage.getDriver() != null) {
                String estado = BasePage.diagnostico();
                scenario.log(estado);                                                                  // dentro del reporte de Cucumber
                System.out.println("---- Diagnostico: " + scenario.getName() + " ----\n" + estado);   // en la consola

                byte[] captura = ((TakesScreenshot) BasePage.getDriver()).getScreenshotAs(OutputType.BYTES);
                scenario.attach(captura, "image/png", scenario.getName());   // dentro del reporte de Cucumber
                guardarCaptura(scenario.getName(), captura);                  // y como archivo: build/screenshots/
            }
        } catch (Exception ignored) {
        } finally {
            BasePage.closeBrowser();
        }
    }

    private static void guardarCaptura(String escenario, byte[] png) throws Exception {
        Path carpeta = Path.of("build", "screenshots");
        Files.createDirectories(carpeta);
        Files.write(carpeta.resolve(escenario.replaceAll("[^A-Za-z0-9._-]+", "_") + ".png"), png);
    }
}