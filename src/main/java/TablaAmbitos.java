import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

final class TablaAmbitos<T> {
    private final Deque<Map<String, T>> ambitos = new ArrayDeque<>();

    TablaAmbitos() {
        abrirBloque();
    }

    void abrirBloque() {
        ambitos.push(new HashMap<>());
    }

    void cerrarBloque() {
        ambitos.pop();
    }

    boolean declaradaEnBloque(String nombre) {
        return ambitos.peek().containsKey(nombre);
    }

    void declarar(String nombre, T dato) {
        ambitos.peek().put(nombre, dato);
    }

    T buscar(String nombre) {
        // Busco de adentro hacia afuera. Si lo encuentro, me quedo con ese.
        for (Map<String, T> bloque : ambitos) {
            if (bloque.containsKey(nombre)) {
                return bloque.get(nombre);
            }
        }
        return null;
    }

    void asignar(String nombre, T dato) {
        for (Map<String, T> bloque : ambitos) {
            if (bloque.replace(nombre, dato) != null) {
                return;
            }
        }
        throw new IllegalStateException("Asignación no validada: " + nombre);
    }
}
