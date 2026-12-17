package pages;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import utils.Parseo;

public class PaginaBolsa extends BasePage {

    private final By plantilla = By.xpath("//div[@data-testid='template-checkout']");
    private final By enlacesProducto = By.xpath("//a[contains(@data-testid,'ml-card-product-mybag') and contains(@data-testid,'brand-link')]");
    private final By botonEliminar = By.xpath("//button[contains(@data-testid,'delete-button')]");
    private final By botonAceptarEliminar = By.cssSelector("[data-testid='delete-product-modal-modal-modal-footer-primary-button']");
    private final By resumen = By.xpath("//div[@data-testid='checkout-payment-summary']");
    private final By botonComprar = By.xpath("//button[@data-testid='checkout-payment-summary-button']");

    // Contenedor de una línea: 'ml-card-product-mybag-' (22 caracteres) + UUID (36) = 58
    private static final String FILA ="./ancestor::div[starts-with(@data-testid,'ml-card-product-mybag-') and string-length(@data-testid)=58][1]";

    public void abrir() {
        navigateTo("https://www.liverpool.com.mx/tienda/cart");
        isVisibleBriefly(plantilla);   // da tiempo a que pinte la bolsa (si está vacía solo cuesta 3 s)
    }

    public int contarLineas() {
        return findAllVisible(enlacesProducto).size();
    }

    public boolean esperarLineas(int esperadas) {
        return waitUntilTrue(() -> contarLineas() == esperadas);
    }

    public List<LineaBolsa> lineas() {
        List<LineaBolsa> lineas = new ArrayList<>();
        for (WebElement enlace : findAllVisible(enlacesProducto)) {
            WebElement fila = enlace.findElement(By.xpath(FILA));
            String id = Parseo.idProducto(enlace.getAttribute("href"));
            String nombre = enlace.getText().trim();
            int cantidad = Integer.parseInt(
                fila.findElement(By.xpath(".//input[@name='quantity']")).getAttribute("value"));
            lineas.add(new LineaBolsa(id, nombre, Parseo.precio(textoPrecio(fila)), cantidad));
        }
        return lineas;
    }

    private String textoPrecio(WebElement linea) {// precio final de la linea si hay precio tachado o con descuento el bueno es el ultimo
        List<WebElement> finales = linea.findElements(By.xpath(".//span[@data-testid='final']"));
        if (!finales.isEmpty() && finales.get(0).isDisplayed()) {
            return finales.get(0).getText();
        }
        List<WebElement> precios = linea.findElements(By.xpath(
            ".//*[(self::p or self::span) and contains(text(),'$') and not(@data-testid='original') and not(contains(@class,'line-through'))]"));
        if (!precios.isEmpty()) {
            return precios.get(precios.size() - 1).getText();
        }
        return "0";
    }


    public BigDecimal subtotal() {
        return valorResumen("Subtotal");
    }

    public BigDecimal descuento() {
        return valorResumen("Descuento");
    }

    private BigDecimal valorResumen(String etiqueta) {  // toma el primer precio que aparece despues del Subtotal 
    // en el texto del resumen
        String texto = findVisible(resumen).getText();
        int i = texto.indexOf(etiqueta);
        int d = i < 0 ? -1 : texto.indexOf('$', i);
        if (d < 0) throw new IllegalStateException("No encontré '" + etiqueta + "' en el resumen: " + texto);
        return Parseo.precio(texto.substring(d));
    }

    public boolean botonComprarDisponible() {
        return isVisible(botonComprar);
    }

    public void irAComprar() {
        clickVisible(botonComprar);
    }

    //Precondición dejar bolsa vacía
    public void vaciar() {
        abrir();
        int vueltas = 20;
        while (vueltas-- > 0 && isVisibleBriefly(enlacesProducto)) {
            int antes = contarLineas();
            try {
                clickVisible(botonEliminar);
                click(botonAceptarEliminar);
                waitUntilTrue(() -> contarLineas() < antes);
            } catch (RuntimeException e) {// Por si el DOM tarda en refrescar
            }
        }
        if (contarLineas() > 0) {
            throw new IllegalStateException("No se pudo vaciar la bolsa; quedan " + contarLineas() + " producto(s)");
        }
    }
}