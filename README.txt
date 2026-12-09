MiniLang | TP de Conceptos y Paradigmas

Variante de mesa: pendiente de confirmación.

Qué hace
Lee un archivo .mini y ejecuta lo que escribiste. Hay variables int, real,
string y bool, operaciones, if/else y print. La versión de práctica tiene
las cinco variantes de la consigna.

Cómo correrlo
Abrir una terminal en la carpeta donde está pom.xml. Se debe usar JDK 17
o superior y Maven. La primera vez Maven puede necesitar Internet.

  mvn clean test
  mvn -q exec:java "-Dexec.args=ejemplos/primero.mini"

Tiene que imprimir 5. Se puede cambiar el archivo del comando por
ejemplos/contador-while.mini o ejemplos/cinco.mini.

Dónde mirar
  MiniLang.g4             Las reglas del lenguaje.
  Main.java               Lee el archivo y llama a cada etapa.
  AnalisisSemantico.java  Revisa tipos y declaraciones.
  Interprete.java         Guarda los valores y ejecuta las instrucciones.
  TablaAmbitos.java       Busca las variables del bloque interno al externo.
  Regresiones.java        Prueba las salidas y los errores.

Algunas decisiones
Cada variable lleva un valor inicial. Un real puede recibir un entero.
El analizador revisa las dos ramas del if. El intérprete ejecuta una sola.
En el switch se elige un caso o se ejecuta default si no hay coincidencia.
La división por cero se detecta al calcular el divisor.
