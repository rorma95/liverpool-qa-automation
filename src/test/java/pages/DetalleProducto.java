package pages;

import org.openqa.selenium.By;

import utils.Parseo;

public class DetalleProducto extends BasePage {

    private final By primeraTalla = By.xpath("(//div[@role='radiogroup'][contains(@data-testid,'size-picker')]//label)[1]");
    private final By tallaDesplegable = By.cssSelector("button[data-testid*='selection-button-simple-picker']");
    private final By opcionesDesplegable = By.cssSelector("button[data-testid*='option-picker-sheet-simple-picker-btn-']");
    private final By agregarBolsa = By.xpath("//button[@data-testid='add-to-bag-button']");
    private final By avisoAgregado = By.xpath("//*[contains(text(),'Agregaste')]");
    private final By noGraciasGarantia = By.cssSelector("[data-testid$='warranty-modal-modal-guarantee-modal-footer-secondary-button']");

    public boolean estaEnDetalle() {
        return waitUrlContains("/tienda/pdp/") && isVisible(agregarBolsa);
    }

    public String idProducto() {
        return Parseo.idProducto(getCurrentUrl());
    }

    public boolean seleccionarPrimeraTalla() {
        if (isVisibleBriefly(primeraTalla)) {
            click(primeraTalla);
            return waitUrlContains("size=");
        }
        if (isVisibleBriefly(tallaDesplegable)) {
            click(tallaDesplegable);
            clickVisible(opcionesDesplegable);
            return waitUrlContains("size=");
        }
        return false;
    }

    public void agregarALaBolsa() {
        click(agregarBolsa);
        waitUntilTrue(() -> isDisplayedNow(avisoAgregado) || isDisplayedNow(noGraciasGarantia));
        if (isVisibleBriefly(noGraciasGarantia)) {
            click(noGraciasGarantia);
            waitUntilTrue(() -> !isDisplayedNow(noGraciasGarantia));
        }
        isVisibleBriefly(avisoAgregado);   // da tiempo a que el producto quede agregado antes de salir de la página
    }

    //caso negativo
    public void intentarAgregarSinTalla() {
        click(agregarBolsa);
    }

    public boolean avisoAgregadoVisible() {
        return isVisibleBriefly(avisoAgregado);
    }
}