import java.math.BigDecimal;

final class Literales {
    private Literales() {}

    static Object leer(MiniLangParser.LiteralContext literal) {
        String texto = literal.getText();
        return switch (Tipo.deLiteral(literal)) {
            case ENTERO, REAL -> new BigDecimal(texto);
            case CADENA -> leerCadena(texto);
            case BOOLEANO -> Boolean.valueOf(texto);
        };
    }

    static Object valorEtiqueta(MiniLangParser.EtiquetaContext etiqueta) {
        Object valor = leer(etiqueta.literal());
        if (etiqueta.signo != null) valor = ((BigDecimal) valor).negate();
        return claveComparacion(valor);
    }

    static Object claveComparacion(Object valor) {
        return valor instanceof BigDecimal numero ? numero.stripTrailingZeros() : valor;
    }

    private static String leerCadena(String literal) {
        StringBuilder texto = new StringBuilder();
        for (int i = 1; i < literal.length() - 1; i++) {
            char caracter = literal.charAt(i);
            if (caracter == '\\') {
                caracter = switch (literal.charAt(++i)) {
                    case 'n' -> '\n';
                    case 'r' -> '\r';
                    case 't' -> '\t';
                    case '"' -> '"';
                    case '\\' -> '\\';
                    default -> throw new IllegalStateException("Escape no reconocido");
                };
            }
            texto.append(caracter);
        }
        return texto.toString();
    }
}
