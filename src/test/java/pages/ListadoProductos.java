package pages;

import org.openqa.selenium.By;

public class ListadoProductos extends BasePage {

    private static final String PRODUCT_LINK =
        "//div[@id='plp-page-card-product-list']//a[contains(@data-testid,'-card-card-link')]";

    public boolean hayResultados() {
        return isVisible(By.xpath(PRODUCT_LINK));
    }

    public void abrirProducto(int posicion) {
        click(By.xpath("(" + PRODUCT_LINK + ")[" + posicion + "]"));
    }
}