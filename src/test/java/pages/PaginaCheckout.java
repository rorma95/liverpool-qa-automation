package pages;

//El ejercicio llega hasta aqui nunca se paga
public class PaginaCheckout extends BasePage {

    public boolean estaCargada() {
        return waitUrlContains("/oneCheckout");
    }
}