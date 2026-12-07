import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class Regresiones {
    private record Caso(String nombre, String programa, String salida, String error) {}

    public static void main(String[] args) {
        List<Caso> casos = List.of(
                bien("while vuelve a evaluar la condición y renueva el ámbito", """
                        var i : int = 0;
                        while (i < 3) {
                            var siguiente : int = i + 1;
                            print(i);
                            i = siguiente;
                        }
                        print(i);
                        """, "0\n1\n2\n3\n"),
                bien("while admite cero vueltas", "while (false) { print(1 / 0); } print(9);", "9\n"),
                bien("while anidado", """
                        var i : int = 0;
                        while (i < 2) {
                            var j : int = 0;
                            while (j < 2) { j = j + 1; print(j); }
                            i = i + 1;
                        }
                        """, "1\n2\n1\n2\n"),
                mal("while exige condición booleana", "while (1) {}", "la condición de while requiere bool"),
                mal("while valida el cuerpo aunque no entre", "while (false) { print(x); }", "no declarada"),
                mal("variable del while fuera de ámbito", "while (false) { var a : int = 1; } print(a);", "no declarada"),
                bien("for inicializa, compara, ejecuta y actualiza en orden", """
                        var total : int = 0;
                        for (var i : int = 1; i < 4; i = i + 1) {
                            var parcial : int = i * 2;
                            total = total + parcial;
                            print(i);
                        }
                        print(total);
                        """, "1\n2\n3\n12\n"),
                bien("for admite cero vueltas", "for (var i : int = 3; i < 3; i = i + 1) { print(1 / 0); } print(0);", "0\n"),
                bien("for preserva un nombre externo sombreado", """
                        var i : int = 9;
                        for (var i : int = i - 9; i < 1; i = i + 1) { print(i); }
                        print(i);
                        """, "0\n9\n"),
                mal("contador for no visible luego del bucle", "for (var i : int = 0; false; i = i + 1) {} print(i);", "no declarada"),
                mal("for exige condición booleana", "for (var i : int = 0; i; i = i + 1) {}", "la condición de for requiere bool"),
                mal("for analiza la actualización aun con cero iteraciones", "for (var i : int = 0; false; i = true) {}", "asignar bool a i"),
                mal("la actualización for no ve variables locales del cuerpo", "for (var i : int = 0; false; i = x) { var x : int = 0; }", "no declarada"),
                bien("do-while siempre corre una vez", "do { print(7); } while (false);", "7\n"),
                bien("do-while continúa mientras sea verdadero", """
                        var n : int = 0;
                        do { n = n + 1; print(n); } while (n < 2);
                        """, "1\n2\n"),
                mal("do-while exige condición booleana", "do {} while (1);", "la condición de do-while requiere bool"),
                mal("condición do-while fuera del ámbito del cuerpo", "do { var prueba : bool = false; } while (prueba);", "no declarada"),
                bien("repeat-until corre una vez aun con corte verdadero", "repeat { print(8); } until (true);", "8\n"),
                bien("repeat-until continúa mientras el corte sea falso", """
                        var n : int = 0;
                        repeat { n = n + 1; print(n); } until (n == 3);
                        """, "1\n2\n3\n"),
                mal("repeat-until exige condición booleana", "repeat {} until (1);", "la condición de repeat-until requiere bool"),
                mal("condición repeat-until fuera del ámbito del cuerpo", "repeat { var prueba : bool = true; } until (prueba);", "no declarada"),
                bien("switch ejecuta solo el caso elegido", """
                        switch (1 + 1) {
                            case 1: print(1 / 0); break;
                            case 2: var x : int = 8; print(x); break;
                            case 3: var x : int = 9; print(x); break;
                            default: print(1 / 0);
                        }
                        print(99);
                        """, "8\n99\n"),
                bien("switch cae al default solo sin coincidencia", "switch (3) { case 1: print(1 / 0); break; default: print(4); break; }", "4\n"),
                bien("switch admite default ausente", "switch (2) { case 1: print(1); break; } print(2);", "2\n"),
                bien("switch normaliza negativos y escala numérica", "switch (-1) { case -1.00: print(8); break; default: print(0); }", "8\n"),
                bien("switch admite cadenas y booleanos anidados", """
                        switch ("a") {
                            case "a":
                                switch (true) { case true: print(4); break; }
                                break;
                        }
                        """, "4\n"),
                mal("switch rechaza etiquetas numéricamente duplicadas", "switch (1) { case 1: break; case 1.0: break; }", "etiqueta de case repetida"),
                mal("switch exige compatibilidad entre selector y etiqueta", "switch (1) { case true: break; }", "etiqueta de case incompatible"),
                mal("switch rechaza signo negativo no numérico", "switch (true) { case -true: break; }", "signo negativo de case requiere un número"),
                mal("switch analiza los casos no seleccionados", "switch (1) { case 1: break; case 2: print(noExiste); break; }", "no declarada"),
                mal("switch analiza default aunque haya coincidencia", "switch (1) { case 1: break; default: print(noExiste); }", "no declarada"),
                mal("switch conserva los nombres del caso dentro del caso", "switch (1) { case 1: var a : int = 2; break; } print(a);", "no declarada"),
                mal("switch requiere break al final de case", "switch (1) { case 1: print(1); }", "sintáctico"),
                bien("precedencia, paréntesis y asociatividad", """
                        print(2 + 3 * 4);
                        print((2 + 3) * 4);
                        print(10 - 4 - 2);
                        print(-2 * 3 + 7);
                        print(false && true || true);
                        """, "14\n20\n4\n1\ntrue\n"),
                bien("tipos, asignación, comentario y condición verdadera", """
                        var cantidad : int = 2;
                        var saldo : real = cantidad;
                        var listo : bool = true;
                        var mensaje : string = "Lucía";
                        saldo = saldo + 0.25; // no se procesa @
                        if (listo && saldo >= 2.25) {
                            print(mensaje);
                            print(saldo);
                        } else { print("error"); }
                        """, "Lucía\n2.25\n"),
                bien("ámbitos y elección de la rama falsa", """
                        var n : int = 1;
                        if (false) {
                            print(n);
                        } else {
                            n = n + 1;
                            var n : bool = false;
                            print(n);
                        }
                        print(n);
                        """, "false\n2\n"),
                bien("cortocircuito y comparación numérica", """
                        print(false && (1 / 0 > 0));
                        print(true || (1 / 0 > 0));
                        print(1 == 1.00);
                        print(!false);
                        print(3 / 2);
                        """, "false\ntrue\ntrue\ntrue\n1.5\n"),
                bien("cadenas con escapes", "print(\"a\\tb\\n\\\"c\\\"\\\\d\");", "a\tb\n\"c\"\\d\n"),
                mal("carácter inválido", "print(@);", "léxico en línea 1, columna 7"),
                mal("cadena sin cierre", "print(\"hola);", "léxico"),
                mal("separador ausente", "print(1)", "sintáctico"),
                mal("tokens sobrantes", "print(1); 9", "sintáctico"),
                mal("uso antes de declarar", "print(n); var n : int = 1;", "no declarada"),
                mal("variable fuera de ámbito", "if (true) { var a : int = 1; } else {} print(a);", "no declarada"),
                mal("redeclaración", "var n : int = 1; var n : int = 0;", "ya declarada"),
                mal("asignación sin declarar", "n = 1;", "no declarada"),
                mal("tipo de declaración incompatible", "var n : int = 1.0;", "asignar real a n"),
                mal("tipo de reasignación incompatible", "var n : int = 1; n = false;", "asignar bool a n"),
                mal("operación incompatible", "print(1 + true);", "operador + incompatible"),
                mal("operación unaria incompatible", "print(!1);", "operador ! incompatible"),
                mal("condición no booleana", "if (1) {} else {}", "requiere bool"),
                mal("validación de rama sin ejecutar", "print(1); if (true) {} else { print(ausente); }", "no declarada"),
                mal("validación estática del lado derecho lógico", "print(false && 100);", "operador && incompatible"),
                mal("división por cero calculado", "var cero : int = 4 - 4; print(1 / cero);", "división por cero"));

        for (Caso caso : casos) verificar(caso);
        System.out.println(casos.size() + " casos aprobados.");
    }

    private static Caso bien(String nombre, String programa, String salida) {
        return new Caso(nombre, programa, salida, null);
    }

    private static Caso mal(String nombre, String programa, String error) {
        return new Caso(nombre, programa, "", error);
    }

    private static void verificar(Caso caso) {
        var bytes = new ByteArrayOutputStream();
        String error = null;
        try (var salida = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            Main.ejecutar(caso.programa(), salida);
        } catch (Fallo fallo) {
            error = fallo.getMessage();
        }
        boolean errorCorrecto = caso.error() == null ? error == null
                : error != null && error.contains(caso.error());
        String salida = bytes.toString(StandardCharsets.UTF_8).replace(System.lineSeparator(), "\n");
        if (!errorCorrecto || !salida.equals(caso.salida())) {
            throw new AssertionError("Caso %s. Salida obtenida: %s. Error obtenido: %s"
                    .formatted(caso.nombre(), salida, error));
        }
    }
}
