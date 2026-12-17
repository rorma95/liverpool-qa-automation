package pages;

import org.openqa.selenium.By;

//para el de inicio de sesionel OTP impide automatizar el login
public class PaginaLogin extends BasePage {

    private final By correo = By.cssSelector("input[type='email'], input[name*='email' i], input[name*='user' i], input[id*='email' i], input[id*='user' i]");
    private final By contrasena = By.cssSelector("input[type='password'], input[name*='password' i], input[id*='password' i]");

    public boolean estaVisible() {
        return isVisible(correo) && isVisible(contrasena);
    }
}