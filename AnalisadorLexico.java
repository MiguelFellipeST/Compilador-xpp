import java.util.HashMap; 
import java.util.Map;
//Bibliotecas para guardar as palavras reservadas,
//para que ao ler uma palavra consiga buscar rápido se ela é um comando da linguagem ou um nome de variável.

public class AnalisadorLexico {
    private String input; 
    private int pos; //Variavel que marca qual letra esta
    private int linhaAtual; 
    private Map<String, Token.Tipo> palavrasReservadas; //guardar palavras reservadas

    public AnalisadorLexico(String input) {
        this.input = input;
        this.pos = 0; 
        this.linhaAtual = 1; 
        inicializarPalavrasReservadas();
    }
// Palavras chave da linguagem X++, inicialização das palavras reservadas
    private void inicializarPalavrasReservadas() {
        palavrasReservadas = new HashMap<>();
        palavrasReservadas.put("class", Token.Tipo.CLASS);
        palavrasReservadas.put("extends", Token.Tipo.EXTENDS);
        palavrasReservadas.put("constructor", Token.Tipo.CONSTRUCTOR);
        palavrasReservadas.put("int", Token.Tipo.INT);
        palavrasReservadas.put("string", Token.Tipo.STRING);
        palavrasReservadas.put("print", Token.Tipo.PRINT);
        palavrasReservadas.put("read", Token.Tipo.READ);
        palavrasReservadas.put("return", Token.Tipo.RETURN);
        palavrasReservadas.put("super", Token.Tipo.SUPER);
        palavrasReservadas.put("if", Token.Tipo.IF);
        palavrasReservadas.put("else", Token.Tipo.ELSE);
        palavrasReservadas.put("for", Token.Tipo.FOR);
        palavrasReservadas.put("break", Token.Tipo.BREAK);
        palavrasReservadas.put("new", Token.Tipo.NEW);
        palavrasReservadas.put("null", Token.Tipo.NULL);
    }
    //Método auxiliar pra pegar o próximo caractere e andar com o ponteiro
    private char nextChar() {
        if (pos < input.length()) {
            return input.charAt(pos++);
        }
        return '\0'; // Se acabou o texto, retorno um caractere nulo
    }
    //Ao ler um caractere a mais pra saber que o número acabou, essa função da o "passo pra trás".
    private void retroceder() {
        if (pos > 0) pos--;
    }
    //Tentar descobrir qual o proximo token
    public Token nextToken() {
        char c = nextChar();

        //While para ignorar espaço, tab ou enter
        while (c == ' ' || c == '\t' || c == '\n' || c == '\r') {
            if (c == '\n') linhaAtual++; 
            c = nextChar();
        }
     //Fim do texto = aviso que acabou (EOF)
        if (c == '\0') return new Token(Token.Tipo.EOF, "EOF", linhaAtual);

        //Caso de ser letra, pode ser uma palavra reservada ou nome de variável
        if (Character.isLetter(c)) {
            StringBuilder sb = new StringBuilder();
            // Juntando as letras e números, se tiver no meio do nome
            while (Character.isLetterOrDigit(c) || c == '_') {
                sb.append(c);
                c = nextChar();
            }
            retroceder();  //Leu um a mais pra saber que a palavra acabou, então volta.
            
            String lexema = sb.toString();  //Verificar se é uma palavra reservada,
            //  caso contrário é identificador.
            if (palavrasReservadas.containsKey(lexema)) {
                return new Token(palavrasReservadas.get(lexema), lexema, linhaAtual);
            }
            return new Token(Token.Tipo.IDENT, lexema, linhaAtual);
        }

          //Se for dígito, é um número inteiro
        if (Character.isDigit(c)) {
            StringBuilder sb = new StringBuilder();
            while (Character.isDigit(c)) {
                sb.append(c);
                c = nextChar();
            }
            retroceder(); // Leu coisa que não é número, volta.
            return new Token(Token.Tipo.INT_CONST, sb.toString(), linhaAtual);
        }

        //Se começar com aspas é uma String
        if (c == '"') {
            StringBuilder sb = new StringBuilder();
            c = nextChar(); // Pulo a primeira aspa
            //Lê até achar a aspas de fechar "" ou o texto acabar
            while (c != '"' && c != '\0') {
                // Se acabou o arquivo e não fechou aspas, é erro
                if (c == '\n') linhaAtual++; 
                sb.append(c);
                c = nextChar();
            }
            if (c == '\0') return new Token(Token.Tipo.ERROR, "String não fechada", linhaAtual);
            return new Token(Token.Tipo.STRING_CONST, sb.toString(), linhaAtual);
        }

         // Tratamento de símbolos e operadores:
        switch (c) {
            case '{': return new Token(Token.Tipo.LBRACE, "{", linhaAtual);
            case '}': return new Token(Token.Tipo.RBRACE, "}", linhaAtual);
            case '(': return new Token(Token.Tipo.LPAREN, "(", linhaAtual);
            case ')': return new Token(Token.Tipo.RPAREN, ")", linhaAtual);
            case '[': return new Token(Token.Tipo.LBRACKET, "[", linhaAtual);
            case ']': return new Token(Token.Tipo.RBRACKET, "]", linhaAtual);
            case ';': return new Token(Token.Tipo.SEMICOLON, ";", linhaAtual);
            case ',': return new Token(Token.Tipo.COMMA, ",", linhaAtual);
            case '.': return new Token(Token.Tipo.DOT, ".", linhaAtual);
            case '+': return new Token(Token.Tipo.PLUS, "+", linhaAtual);
            case '-': return new Token(Token.Tipo.MINUS, "-", linhaAtual);
            case '*': return new Token(Token.Tipo.MULT, "*", linhaAtual);
            case '%': return new Token(Token.Tipo.MOD, "%", linhaAtual);
            
            case '/': 
                char next = nextChar();
                if (next == '/') {
                    // Comentario = consumir tudo até o fim da linha
                    char temp = nextChar();
                    while (temp != '\n' && temp != '\0') {
                        temp = nextChar();
                    }
                    // Se parou no enter, conta a linha
                    if (temp == '\n') linhaAtual++;
                    // Chama nextToken() de novo para pegar o próximo token válido
                    // ignora totalmente o comentário que acabou de passar.
                    return nextToken(); 
                } else {
                    retroceder(); // Não era comentário (era divisão), devolve o caractere
                    return new Token(Token.Tipo.DIV, "/", linhaAtual);
                }

            case '=':  // Na gramática X++ descrita no trabalho,
                // interpretei que o '=' é usado tanto pra atribuir quanto pra comparar igualdade
                return new Token(Token.Tipo.ASSIGN, "=", linhaAtual);
            case '!':   // Se é '!=', correto. Se for só '!' é erro
                if (nextChar() == '=') return new Token(Token.Tipo.NEQ, "!=", linhaAtual);
                retroceder();
                return new Token(Token.Tipo.ERROR, "!", linhaAtual);

            case '<': // Pode ser menor (<) ou menor igual (<=)
                if (nextChar() == '=') return new Token(Token.Tipo.LE, "<=", linhaAtual);
                retroceder(); 
                return new Token(Token.Tipo.LT, "<", linhaAtual);

            case '>': // Pode ser maior (>) ou maior igual (>=)
                if (nextChar() == '=') return new Token(Token.Tipo.GE, ">=", linhaAtual);
                retroceder();
                return new Token(Token.Tipo.GT, ">", linhaAtual);
        }
        // Se chega até aqui, é algum caractere estranho que a linguagem não aceita
        return new Token(Token.Tipo.ERROR, String.valueOf(c), linhaAtual);
    }
}