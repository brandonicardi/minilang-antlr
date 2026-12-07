# MiniLang · intérprete con Java y ANTLR

Este proyecto de práctica para Conceptos y Paradigmas implementa un lenguaje imperativo chico. El código y la documentación se prepararon con asistencia de IA. Incluye cinco variantes para ensayar la defensa. La variante asignada para la entrega queda pendiente de confirmación.

## Compilar y probar

Abrí una terminal en esta carpeta. Con JDK 17, Maven y acceso inicial a sus dependencias, verificá `java -version` y `mvn -version`. Maven tiene que usar JDK 17 o superior para compilar con destino 17.

```powershell
mvn clean test
mvn -q exec:java '-Dexec.args=ejemplos/cinco.mini'
```

La primera instrucción genera lexer, parser y Visitor, compila y corre las regresiones. La segunda ejecuta las cinco variantes en un archivo. La salida esperada es la siguiente.

```text
while
0
1
for
3
4
do-while
5
repeat-until
1
2
switch
Martes
```

El 7/12 pasaron los 54 casos y la demo `cinco.mini` funcionó con Java 17 y ANTLR 4.13.1, la versión del `pom.xml`. Se verificaron ambos comandos desde la carpeta del proyecto con Maven 3.9.9.

`ejemplos/error-tipo.mini` falla durante el análisis semántico. `ejemplos/division-por-cero.mini` pasa el análisis de tipos y falla al evaluar el divisor. Probá ambos reemplazando el archivo del comando. La entrada usa UTF-8. El programa recibe una ruta, envía los resultados a la salida estándar y los errores a la salida de error con línea y columna. Devuelve `0` al completar, `1` si el programa fuente falla y `2` para errores de uso o lectura.

## Reglas de esta implementación

- Una variable se declara con `var nombre : tipo = expresión;` y luego se reasigna con `nombre = expresión;`. Los tipos admitidos son `int`, `real`, `string` y `bool`. Inicializá cada variable. Un `real` acepta un `int`. La conversión inversa requiere una decisión del lenguaje y queda fuera de esta sintaxis.
- Usá `//` para comentarios de línea, `print(expr);` para imprimir e `if (condición) { ... } else { ... }` para elegir una rama. Los bloques permiten declarar nombres locales y pueden sombrear un nombre externo. Una redeclaración en el mismo bloque es un error.
- De mayor a menor precedencia, se evalúan unarios `!` y `-`, multiplicación y división, suma y resta, orden, igualdad, `&&` y `||`. Los paréntesis agrupan. Los operadores binarios del mismo nivel asocian a izquierda. Las comparaciones de orden requieren números. La igualdad acepta dos números o dos valores del mismo tipo.
- Las cadenas se escriben entre comillas dobles, con escapes `\n`, `\r`, `\t`, `\\` y `\"`. Los identificadores usan letras ASCII, dígitos y guion bajo, con letra o guion bajo al inicio.
- La división siempre tiene tipo `real`. Los números se representan con `BigDecimal`. La división usa `DECIMAL128`, que da 34 cifras significativas y redondea si el cociente no termina. La salida numérica omite los ceros decimales finales. El cero se comprueba al evaluar el divisor para respetar ramas y cortocircuito.

## Cinco variantes

| Forma | Regla de ejecución |
| --- | --- |
| `while (condición) { ... }` | Comprueba antes del cuerpo. Puede ejecutar cero vueltas. |
| `for (var i : int = 0; i < 5; i = i + 1) { ... }` | Declara una vez, comprueba, ejecuta y actualiza. El contador es visible dentro del `for` y su cuerpo. Cada vuelta abre un ámbito para el cuerpo. |
| `do { ... } while (condición);` | Ejecuta el cuerpo al menos una vez. Repite mientras la condición sea verdadera. |
| `repeat { ... } until (condición);` | Ejecuta el cuerpo al menos una vez. Termina al hacerse verdadera la condición de corte. |
| `switch (expr) { case 1: print(1); break; default: print(0); }` | Evalúa el selector una vez. Ejecuta un caso coincidente o el `default` opcional. Requiere un `break;` al final de cada `case`. Cada rama tiene su propio ámbito. |

Los cuatro bucles exigen condiciones `bool`. En los ciclos con condición al final, las variables declaradas dentro del cuerpo dejan de estar disponibles antes de comprobarla. Las etiquetas de `switch` son literales compatibles con el selector. `1` y `1.0` representan el mismo valor para la selección y quedan rechazadas como etiquetas duplicadas dentro del mismo bloque.

## Recorré el proyecto

| Archivo | Qué leer |
| --- | --- |
| `src/main/antlr4/MiniLang.g4` | Reglas de sentencias, prioridad de operadores y tokens ignorados. |
| `Main.java` | Lee el archivo, distingue errores léxicos y sintácticos y ejecuta los dos Visitor en orden. |
| `AnalisisSemantico.java` | Valida tipos, ámbitos, condiciones y todos los cuerpos, incluso los que quedan sin ejecutar. |
| `Interprete.java` | Ejecuta el cuerpo o la rama que corresponde, evalúa valores y maneja el cortocircuito y la división. |
| `Tipo.java`, `TablaAmbitos.java` | Reglas de asignación y pila compartida de ámbitos para tipos y valores. |
| `Literales.java` | Lee constantes y unifica la comparación numérica de valores como `1` y `1.0`. |
| `src/test/java/Regresiones.java` | Entradas, resultados y errores esperados. |

Para practicar el ejemplo base, usá `ejemplos/aprobacion.mini`, que imprime `Aprobado` y `7.5`. `ejemplos/contador-while.mini` imprime del `0` al `4` y permite ensayar el caso de cero vueltas cambiando el valor inicial a `5`.
