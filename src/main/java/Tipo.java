enum Tipo {
    ENTERO("int"), REAL("real"), CADENA("string"), BOOLEANO("bool");

    final String nombre;

    Tipo(String nombre) {
        this.nombre = nombre;
    }

    static Tipo desde(String nombre) {
        return switch (nombre) {
            case "int" -> ENTERO;
            case "real" -> REAL;
            case "string" -> CADENA;
            case "bool" -> BOOLEANO;
            default -> throw new IllegalStateException("Tipo no reconocido: " + nombre);
        };
    }

    static Tipo deLiteral(MiniLangParser.LiteralContext literal) {
        if (literal.ENTERO() != null) return ENTERO;
        if (literal.REAL() != null) return REAL;
        if (literal.CADENA() != null) return CADENA;
        return BOOLEANO;
    }

    boolean numerico() {
        return this == ENTERO || this == REAL;
    }

    boolean admite(Tipo origen) {
        return this == origen || (this == REAL && origen == ENTERO);
    }

    boolean comparableCon(Tipo otro) {
        return this == otro || (numerico() && otro.numerico());
    }
}
