package pages;

import java.math.BigDecimal;

public record LineaBolsa(String idProducto, String nombre, BigDecimal precio, int cantidad) {}