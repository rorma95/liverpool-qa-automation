package utils;

import pages.BasePage;
import pages.PaginaPrincipal;

//abre Chrome con el perfil de la suite para iniciar sesion una vez
public class PrepararSesion {

    public static void main(String[] args) throws Exception {
        BasePage.startBrowser(true);
        new PaginaPrincipal().abrir();
        System.out.println("Inicia sesión manualmente (con el OTP). Tienes 2 minutos...");
        Thread.sleep(120_000);   // aquí sí es aceptable: es una herramienta manual, no una prueba
        BasePage.closeBrowser();
    }
}