package utils;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

//Convertir textos de la página en datos
public final class Parseo {

    private static final Pattern PRECIO = Pattern.compile("\\$\\s*(\\d{1,3}(?:,\\d{3})*)(?:[.\\s]*(\\d{2}))?");
    private static final Pattern ID_PRODUCTO = Pattern.compile("/pdp/[^/]+/(\\d+)");

    private Parseo() {}

    public static BigDecimal precio(String texto) {
        Matcher m = PRECIO.matcher(texto == null ? "" : texto);
        if (!m.find()) throw new IllegalArgumentException("Precio no reconocido: '" + texto + "'");
        String centavos = m.group(2) == null ? "00" : m.group(2);
        return new BigDecimal(m.group(1).replace(",", "") + "." + centavos);
    }

    public static String idProducto(String url) {
        Matcher m = ID_PRODUCTO.matcher(url == null ? "" : url);
        return m.find() ? m.group(1) : "";
    }
}