import org.antlr.v4.runtime.Token;

final class Fallo extends RuntimeException {
    Fallo(String fase, int linea, int columna, String detalle) {
        super("Error %s en línea %d, columna %d: %s".formatted(fase, linea, columna, detalle));
    }

    Fallo(String fase, Token token, String detalle) {
        this(fase, token.getLine(), token.getCharPositionInLine() + 1, detalle);
    }
}
