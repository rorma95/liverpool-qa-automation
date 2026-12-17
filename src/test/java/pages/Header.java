package pages;

import org.openqa.selenium.By;

public class Header extends BasePage {

    private final By categoriasButton = By.xpath("//button[contains(@data-testid,'header-button-category')]");
    private final By menuPanel = By.xpath("//div[@role='dialog'][contains(@data-testid,'header-menu-categories')]");
    private final By searchInput = By.cssSelector("input[placeholder='Buscar por producto, categoría y más...']");
    private final By accountName = By.xpath("//button[.//span[@data-testid='account_circle']]//span[contains(@class,'text-ellipsis')]");
    private final By guestButton = By.xpath("//button[contains(@data-testid,'container-guest-button')]");

    public void goToCategory(String categoria, String subcategoria) {
        By categoriaItem = By.xpath("//a[contains(@data-testid,'menu-category-item')][contains(normalize-space(.),'" + categoria + "')]");
        By subcategoriaLink = By.xpath("//a[@aria-label='" + subcategoria + "']");

        if (!isDisplayedNow(menuPanel)) {
            click(categoriasButton);          
        }
        waitUntilVisible(menuPanel);
        hoverUntilVisible(categoriaItem, subcategoriaLink);
        clickByScript(subcategoriaLink);     
    }

    public void search(String texto) {
        typeAndEnter(searchInput, texto);
    }

    public boolean isSessionActive() {
        return waitUntilTrue(() -> {
            String nombre = textIfPresent(accountName);
            return !nombre.isBlank() && !nombre.toLowerCase().contains("iniciar sesión");
        });
    }

    public boolean isGuest() {
        return isVisible(guestButton);
    }
}