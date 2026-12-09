import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

public final class Main {
    public static void main(String[] args) {
        int estado = ejecutarArchivo(args, System.out, System.err);
        if (estado != 0) System.exit(estado);
    }

    static int ejecutarArchivo(String[] args, PrintStream salida, PrintStream errores) {
        if (args.length != 1) {
            errores.println("Uso: Main <archivo.mini>");
            return 2;
        }
        try {
            String programa = Files.readString(Path.of(args[0]), StandardCharsets.UTF_8);
            ejecutar(programa, salida);
            return 0;
        } catch (InvalidPathException | IOException error) {
            errores.println("Error al leer el archivo: " + error.getMessage());
            return 2;
        } catch (Fallo error) {
            errores.println(error.getMessage());
            return 1;
        }
    }

    static void ejecutar(String programa, PrintStream salida) {
        // Primero separo el texto en tokens.
        var lexer = new MiniLangLexer(CharStreams.fromString(programa));
        lexer.removeErrorListeners();
        lexer.addErrorListener(new Detector("léxico"));

        var tokens = new CommonTokenStream(lexer);
        tokens.fill();
        // Con los tokens, el parser arma el árbol.
        var parser = new MiniLangParser(tokens);
        parser.removeErrorListeners();
        parser.addErrorListener(new Detector("sintáctico"));

        var arbol = parser.programa();
        // Mismo árbol, dos recorridos: primero reviso tipos y después ejecuto.
        new AnalisisSemantico().visit(arbol);
        new Interprete(salida).visit(arbol);
    }

    private static final class Detector extends BaseErrorListener {
        private final String fase;

        Detector(String fase) {
            this.fase = fase;
        }

        @Override
        public void syntaxError(Recognizer<?, ?> recognizer, Object simbolo, int linea,
                                int columna, String detalle, RecognitionException error) {
            throw new Fallo(fase, linea, columna + 1, detalle);
        }
    }
}
