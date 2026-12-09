import java.util.HashSet;
import java.util.Set;
import org.antlr.v4.runtime.Token;

final class AnalisisSemantico extends MiniLangBaseVisitor<Tipo> {
    // Acá guardo qué tipo tiene cada variable.
    private final TablaAmbitos<Tipo> tipos = new TablaAmbitos<>();

    @Override
    public Tipo visitDeclararVariable(MiniLangParser.DeclararVariableContext nodo) {
        Token id = nodo.ID().getSymbol();
        if (tipos.declaradaEnBloque(id.getText())) {
            throw error(id, "variable ya declarada en este bloque: " + id.getText());
        }
        Tipo tipo = Tipo.desde(nodo.tipo().getText());
        exigirAsignable(id, tipo, visit(nodo.expr()));
        tipos.declarar(id.getText(), tipo);
        return null;
    }

    @Override
    public Tipo visitAsignarVariable(MiniLangParser.AsignarVariableContext nodo) {
        Token id = nodo.ID().getSymbol();
        exigirAsignable(id, tipoDeVariable(id), visit(nodo.expr()));
        return null;
    }

    @Override
    public Tipo visitCondicional(MiniLangParser.CondicionalContext nodo) {
        exigirCondicion(nodo.expr(), "if");
        // Reviso las dos ramas aunque después se ejecute una sola.
        visit(nodo.bloque(0));
        visit(nodo.bloque(1));
        return null;
    }

    @Override
    public Tipo visitMientras(MiniLangParser.MientrasContext nodo) {
        exigirCondicion(nodo.expr(), "while");
        visit(nodo.bloque());
        return null;
    }

    @Override
    public Tipo visitPara(MiniLangParser.ParaContext nodo) {
        tipos.abrirBloque();
        try {
            visit(nodo.declararVariable());
            exigirCondicion(nodo.expr(), "for");
            visit(nodo.asignarVariable());
            visit(nodo.bloque());
            return null;
        } finally {
            tipos.cerrarBloque();
        }
    }

    @Override
    public Tipo visitHacerMientras(MiniLangParser.HacerMientrasContext nodo) {
        visit(nodo.bloque());
        exigirCondicion(nodo.expr(), "do-while");
        return null;
    }

    @Override
    public Tipo visitRepetirHasta(MiniLangParser.RepetirHastaContext nodo) {
        visit(nodo.bloque());
        exigirCondicion(nodo.expr(), "repeat-until");
        return null;
    }

    @Override
    public Tipo visitSeleccion(MiniLangParser.SeleccionContext nodo) {
        Tipo selector = visit(nodo.expr());
        Set<Object> etiquetas = new HashSet<>();
        for (var caso : nodo.caso()) {
            var etiqueta = caso.etiqueta();
            Tipo tipoEtiqueta = Tipo.deLiteral(etiqueta.literal());
            if (etiqueta.signo != null && !tipoEtiqueta.numerico()) {
                throw error(etiqueta.signo, "el signo negativo de case requiere un número");
            }
            if (!selector.comparableCon(tipoEtiqueta)) {
                throw error(etiqueta.getStart(), "etiqueta de case incompatible con %s: %s"
                        .formatted(selector.nombre, tipoEtiqueta.nombre));
            }
            if (!etiquetas.add(Literales.valorEtiqueta(etiqueta))) {
                throw error(etiqueta.getStart(), "etiqueta de case repetida: " + etiqueta.getText());
            }
            visit(caso.cuerpo());
        }
        if (nodo.porDefecto() != null) visit(nodo.porDefecto().cuerpo());
        return null;
    }

    @Override
    public Tipo visitCuerpo(MiniLangParser.CuerpoContext nodo) {
        tipos.abrirBloque();
        try {
            return super.visitCuerpo(nodo);
        } finally {
            tipos.cerrarBloque();
        }
    }

    @Override
    public Tipo visitParentesis(MiniLangParser.ParentesisContext nodo) {
        return visit(nodo.expr());
    }

    @Override
    public Tipo visitVariable(MiniLangParser.VariableContext nodo) {
        return tipoDeVariable(nodo.ID().getSymbol());
    }

    @Override
    public Tipo visitConstante(MiniLangParser.ConstanteContext nodo) {
        return Tipo.deLiteral(nodo.literal());
    }

    @Override
    public Tipo visitUnaria(MiniLangParser.UnariaContext nodo) {
        Tipo tipo = visit(nodo.expr());
        String operador = nodo.op.getText();
        if ((operador.equals("!") && tipo == Tipo.BOOLEANO)
                || (operador.equals("-") && tipo.numerico())) {
            return tipo;
        }
        throw error(nodo.op, "operador " + operador + " incompatible con " + tipo.nombre);
    }

    @Override
    public Tipo visitBinaria(MiniLangParser.BinariaContext nodo) {
        Tipo izq = visit(nodo.izq);
        Tipo der = visit(nodo.der);
        boolean ambosNumericos = izq.numerico() && der.numerico();
        String operador = nodo.op.getText();
        Tipo resultado = switch (operador) {
            case "+", "-", "*" -> ambosNumericos ? tipoNumerico(izq, der) : null;
            case "/" -> ambosNumericos ? Tipo.REAL : null;
            case "<", "<=", ">", ">=" -> ambosNumericos ? Tipo.BOOLEANO : null;
            case "==", "!=" -> izq.comparableCon(der) ? Tipo.BOOLEANO : null;
            case "&&", "||" -> izq == Tipo.BOOLEANO && der == Tipo.BOOLEANO ? Tipo.BOOLEANO : null;
            default -> throw new IllegalStateException("Operador no reconocido: " + operador);
        };
        if (resultado == null) {
            throw error(nodo.op, "operador %s incompatible con %s y %s"
                    .formatted(operador, izq.nombre, der.nombre));
        }
        return resultado;
    }

    private Tipo tipoDeVariable(Token id) {
        Tipo tipo = tipos.buscar(id.getText());
        if (tipo == null) {
            throw error(id, "variable no declarada: " + id.getText());
        }
        return tipo;
    }

    private void exigirCondicion(MiniLangParser.ExprContext expr, String construccion) {
        if (visit(expr) != Tipo.BOOLEANO) {
            throw error(expr.getStart(), "la condición de " + construccion + " requiere bool");
        }
    }

    private static Tipo tipoNumerico(Tipo izq, Tipo der) {
        return izq == Tipo.REAL || der == Tipo.REAL ? Tipo.REAL : Tipo.ENTERO;
    }

    private static void exigirAsignable(Token id, Tipo destino, Tipo origen) {
        if (!destino.admite(origen)) {
            throw error(id, "no se puede asignar %s a %s (%s)"
                    .formatted(origen.nombre, id.getText(), destino.nombre));
        }
    }

    private static Fallo error(Token token, String detalle) {
        return new Fallo("semántico", token, detalle);
    }
}
