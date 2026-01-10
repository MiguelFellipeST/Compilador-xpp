public class Token {
    //Criei uma lista com todos os tipos de coisas que a linguagem aceita, 
    // separei em grupos pra ficar mais fácil de organizar
    public enum Tipo {
        //Essas são as palavras reservadas da linguagem
        CLASS, EXTENDS, CONSTRUCTOR, INT, STRING, PRINT, READ, RETURN, SUPER, IF, ELSE, FOR, BREAK, NEW, NULL,
        //Identificadores e valores fixos 
        IDENT, INT_CONST, STRING_CONST,
        //Símbolos:
        LBRACE, RBRACE,     // { }
        SEMICOLON,          // ;
        LPAREN, RPAREN,     // ( )
        LBRACKET, RBRACKET, // [ ]
        COMMA,              // ,
        DOT,                // .
        // Operadores de comparação e atribuição
        ASSIGN,             // = Na gramática o = serve tanto para atribuir quanto para comparar, 
        // não sei se era proposital no pdf
        NEQ,                // !=
        LT, GT,             // < >
        LE, GE,             // <= >=
        // Operadores matematicos 
        PLUS, MINUS, MULT, DIV, MOD, // + - * / %
        // Controle de fim de arquivo e erro
        EOF, ERROR
    }

    public Tipo tipo;   // Tipo do token 
    public String lexema; 
    public int linha;

    public Token(Tipo tipo, String lexema, int linha) {
        this.tipo = tipo;
        this.lexema = lexema;
        this.linha = linha;   
     }

    // Fiz esse método só pra facilitar na hora de imprimir no console e visualizar como esta
    @Override
    public String toString() {
        return "<" + tipo + ", \"" + lexema + "\", Linha: " + linha + ">";
    }
}