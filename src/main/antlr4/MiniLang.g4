grammar MiniLang;

// Leo las sentencias hasta el final del archivo.
programa : sentencia* EOF ;

sentencia
    : declararVariable ';'                       # SentenciaDeclaracion
    | asignarVariable ';'                        # SentenciaAsignacion
    | 'print' '(' expr ')' ';'                     # Salida
    | 'if' '(' expr ')' bloque 'else' bloque        # Condicional
    | 'while' '(' expr ')' bloque                   # Mientras
    | 'for' '(' declararVariable ';' expr ';' asignarVariable ')' bloque # Para
    | 'do' bloque 'while' '(' expr ')' ';'           # HacerMientras
    | 'repeat' bloque 'until' '(' expr ')' ';'        # RepetirHasta
    | 'switch' '(' expr ')' '{' caso+ porDefecto? '}' # Seleccion
    ;

declararVariable : 'var' ID ':' tipo '=' expr ;
asignarVariable : ID '=' expr ;
bloque : '{' cuerpo '}' ;
cuerpo : sentencia* ;
caso : 'case' etiqueta ':' cuerpo 'break' ';' ;
porDefecto : 'default' ':' cuerpo ('break' ';')? ;
etiqueta : signo='-'? literal ;
tipo : 'int' | 'real' | 'string' | 'bool' ;

// Por este orden, en 2 + 3 * 4 se agrupa primero 3 * 4.
expr
    : '(' expr ')'                                 # Parentesis
    | op=('!'|'-') expr                            # Unaria
    | izq=expr op=('*'|'/') der=expr                # Binaria
    | izq=expr op=('+'|'-') der=expr                # Binaria
    | izq=expr op=('<'|'<='|'>'|'>=') der=expr      # Binaria
    | izq=expr op=('=='|'!=') der=expr              # Binaria
    | izq=expr op='&&' der=expr                     # Binaria
    | izq=expr op='||' der=expr                     # Binaria
    | ID                                           # Variable
    | literal                                      # Constante
    ;

literal : ENTERO | REAL | CADENA | 'true' | 'false' ;

REAL : [0-9]+ '.' [0-9]+ ;
ENTERO : [0-9]+ ;
CADENA : '"' (~["\\\r\n] | '\\' ["\\nrt])* '"' ;
ID : [a-zA-Z_] [a-zA-Z_0-9]* ;
COMENTARIO : '//' ~[\r\n]* -> skip ;
ESPACIO : [ \t\r\n]+ -> skip ;
