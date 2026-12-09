import java.io.PrintStream;
import java.math.BigDecimal;
import java.math.MathContext;
import org.antlr.v4.runtime.Token;

final class Interprete extends MiniLangBaseVisitor<Object> {
    // Acá sí guardo el valor que tiene cada variable.
    private final TablaAmbitos<Object> valores = new TablaAmbitos<>();
    private final PrintStream salida;

    Interprete(PrintStream salida) {
        this.salida = salida;
    }

    @Override
    public Object visitDeclararVariable(MiniLangParser.DeclararVariableContext nodo) {
        valores.declarar(nodo.ID().getText(), visit(nodo.expr()));
        return null;
    }

    @Override
    public Object visitAsignarVariable(MiniLangParser.AsignarVariableContext nodo) {
        valores.asignar(nodo.ID().getText(), visit(nodo.expr()));
        return null;
    }

    @Override
    public Object visitSalida(MiniLangParser.SalidaContext nodo) {
        Object valor = visit(nodo.expr());
        if (valor instanceof BigDecimal numero) {
            salida.println(numero.stripTrailingZeros().toPlainString());
        } else {
            salida.println(valor);
        }
        return null;
    }

    @Override
    public Object visitCondicional(MiniLangParser.CondicionalContext nodo) {
        boolean condicion = (Boolean) visit(nodo.expr());
        return visit(nodo.bloque(condicion ? 0 : 1));
    }

    @Override
    public Object visitMientras(MiniLangParser.MientrasContext nodo) {
        // Si arranca en falso, el cuerpo hace cero vueltas.
        while ((Boolean) visit(nodo.expr())) {
            visit(nodo.bloque());
        }
        return null;
    }

    @Override
    public Object visitPara(MiniLangParser.ParaContext nodo) {
        valores.abrirBloque();
        try {
            visit(nodo.declararVariable());
            while ((Boolean) visit(nodo.expr())) {
                visit(nodo.bloque());
                visit(nodo.asignarVariable());
            }
            return null;
        } finally {
            valores.cerrarBloque();
        }
    }

    @Override
    public Object visitHacerMientras(MiniLangParser.HacerMientrasContext nodo) {
        do {
            visit(nodo.bloque());
        } while ((Boolean) visit(nodo.expr()));
        return null;
    }

    @Override
    public Object visitRepetirHasta(MiniLangParser.RepetirHastaContext nodo) {
        // En repeat-until, cuando la condición da true se corta.
        do {
            visit(nodo.bloque());
        } while (!(Boolean) visit(nodo.expr()));
        return null;
    }

    @Override
    public Object visitSeleccion(MiniLangParser.SeleccionContext nodo) {
        // Evalúo el selector una vez y ejecuto el primer caso que coincide.
        Object selector = Literales.claveComparacion(visit(nodo.expr()));
        for (var caso : nodo.caso()) {
            if (selector.equals(Literales.valorEtiqueta(caso.etiqueta()))) {
                return visit(caso.cuerpo());
            }
        }
        if (nodo.porDefecto() != null) visit(nodo.porDefecto().cuerpo());
        return null;
    }

    @Override
    public Object visitCuerpo(MiniLangParser.CuerpoContext nodo) {
        valores.abrirBloque();
        try {
            return super.visitCuerpo(nodo);
        } finally {
            valores.cerrarBloque();
        }
    }

    @Override
    public Object visitParentesis(MiniLangParser.ParentesisContext nodo) {
        return visit(nodo.expr());
    }

    @Override
    public Object visitVariable(MiniLangParser.VariableContext nodo) {
        return valores.buscar(nodo.ID().getText());
    }

    @Override
    public Object visitConstante(MiniLangParser.ConstanteContext nodo) {
        return Literales.leer(nodo.literal());
    }

    @Override
    public Object visitUnaria(MiniLangParser.UnariaContext nodo) {
        Object valor = visit(nodo.expr());
        return nodo.op.getText().equals("!") ? !(Boolean) valor : ((BigDecimal) valor).negate();
    }

    @Override
    public Object visitBinaria(MiniLangParser.BinariaContext nodo) {
        String operador = nodo.op.getText();
        Object izq = visit(nodo.izq);
        // Java evalúa el lado derecho de && o || solo cuando hace falta.
        switch (operador) {
            case "&&": return (Boolean) izq && (Boolean) visit(nodo.der);
            case "||": return (Boolean) izq || (Boolean) visit(nodo.der);
        }

        Object der = visit(nodo.der);
        if (operador.equals("==") || operador.equals("!=")) {
            boolean iguales = Literales.claveComparacion(izq).equals(Literales.claveComparacion(der));
            return operador.equals("==") == iguales;
        }

        BigDecimal a = (BigDecimal) izq;
        BigDecimal b = (BigDecimal) der;
        return switch (operador) {
            case "+" -> a.add(b);
            case "-" -> a.subtract(b);
            case "*" -> a.multiply(b);
            case "/" -> dividir(a, b, nodo.op);
            case "<" -> a.compareTo(b) < 0;
            case "<=" -> a.compareTo(b) <= 0;
            case ">" -> a.compareTo(b) > 0;
            case ">=" -> a.compareTo(b) >= 0;
            default -> throw new IllegalStateException("Operador no reconocido: " + operador);
        };
    }

    private static BigDecimal dividir(BigDecimal numerador, BigDecimal denominador, Token operador) {
        if (denominador.signum() == 0) {
            throw new Fallo("de ejecución", operador, "división por cero");
        }
        return numerador.divide(denominador, MathContext.DECIMAL128);
    }

}
