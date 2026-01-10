public class AnalisadorSintatico {
    private AnalisadorLexico lexico;
    private Token tokenAtual;

    public AnalisadorSintatico(AnalisadorLexico lexico) {
        this.lexico = lexico;
        this.tokenAtual = lexico.nextToken();
    }

    //Metodo de comparação do token atual
    private void match(Token.Tipo tipoEsperado) {
        if (tokenAtual.tipo == tipoEsperado) {
            tokenAtual = lexico.nextToken();
        } else {
            erro("Esperado: " + tipoEsperado + ", mas encontrado: " + tokenAtual.tipo);
        }
    }

    //Para o programa e avisa que tem erro no codigo
    private void erro(String mensagem) {
        // Mostra a LINHA do erro
        throw new RuntimeException("Erro Sintático (Linha " + tokenAtual.linha + "): " + mensagem + " no token " + tokenAtual.lexema);
    }

    // Ajuda a verificar se o token atual é um tipo de variável (int, string ou identificador de classe)
    private boolean isType() {
        return tokenAtual.tipo == Token.Tipo.INT || 
               tokenAtual.tipo == Token.Tipo.STRING || 
               tokenAtual.tipo == Token.Tipo.IDENT;
    }

    public void analisar() {
        //Se o primeiro token for "class" = lista de classes.
        //Se for EOF direto = arquivo vazio 
        if (tokenAtual.tipo == Token.Tipo.CLASS) {
            classlist();
        }
        
        //Depois de ler todas as classes, tem que ter acabado o arquivo
        if (tokenAtual.tipo != Token.Tipo.EOF) {
            erro("Esperava o fim do arquivo, mas ainda tem coisa escrita.");
        } else {
            System.out.println("Sucesso, código analisado corretamente.");
        }
    }

    //Regra: <classlist> → <classdecl> [<classlist>]
    private void classlist() {
        // Lê a declaração da classe atual
        classdecl();
        // Depois de ler uma classe analisa se há outra seguinte
        // Recursão caso haja 
        if (tokenAtual.tipo == Token.Tipo.CLASS) {
            classlist();
        }
    }

    // Regra: <classdecl> → “class” “ident” [“extends” “ident”] <classbody>
    private void classdecl() {
        System.out.println("Lendo declaração de classe...");
        
        match(Token.Tipo.CLASS); //Consome "class"
        match(Token.Tipo.IDENT); //Consome o nome da classe

        //Verifica se tem herança 
        if (tokenAtual.tipo == Token.Tipo.EXTENDS) {
            match(Token.Tipo.EXTENDS); //Consome "extends"
            match(Token.Tipo.IDENT);   //Consome o nome da classe pai
        }

        //Lê o corpo da classe 
        classbody();
    }

    //Regra: <classbody> → “{” [<classlist>] (<vardecl> ”;”)* ... “}”
    private void classbody() {
        match(Token.Tipo.LBRACE);

        // Classes aninhadas 
        if (tokenAtual.tipo == Token.Tipo.CLASS) {
            classlist();
        }

        // Loop decide na hora conforme a ordem estrita 
        while (tokenAtual.tipo != Token.Tipo.RBRACE && tokenAtual.tipo != Token.Tipo.EOF) {
            
            if (tokenAtual.tipo == Token.Tipo.CONSTRUCTOR) {
                constructdecl();
            } else if (isType()) {
                // Se começou com tipo int, string, ident, pode ser variável ou método.
                Token tipoGuardado = tokenAtual;
                match(tokenAtual.tipo); // Consome tipo
                
                // Se tiver colchetes é array 
                while (tokenAtual.tipo == Token.Tipo.LBRACKET) {
                    match(Token.Tipo.LBRACKET);
                    match(Token.Tipo.RBRACKET);
                }

                match(Token.Tipo.IDENT); // Consome nome

                if (tokenAtual.tipo == Token.Tipo.LPAREN) {
                    // Abriu parênteses = metodo, se não é variavel
                    methodbody(); 
                } else {
                    vardeclResto(); 
                    match(Token.Tipo.SEMICOLON); // Variável termina com ;
                }
            } else {
                erro("Declaração inválida dentro da classe. Esperava variável, método ou construtor.");
            }
        }

        match(Token.Tipo.RBRACE);
        System.out.println("Fim da classe.");
    }

    // <vardecl> (parte do resto, pois já li o tipo e o primeiro nome lá no loop da classe ou statement)
    private void vardeclResto() {
        //Verifica se tem array declarado depois do nome: ident[]
        while (tokenAtual.tipo == Token.Tipo.LBRACKET) {
            match(Token.Tipo.LBRACKET);
            match(Token.Tipo.RBRACKET);
        }

        // Verifica se tem mais variáveis do mesmo tipo separadas por vírgula
        while (tokenAtual.tipo == Token.Tipo.COMMA) {
            match(Token.Tipo.COMMA);
            match(Token.Tipo.IDENT);
            // Arrays na variável seguinte também
            while (tokenAtual.tipo == Token.Tipo.LBRACKET) {
                match(Token.Tipo.LBRACKET);
                match(Token.Tipo.RBRACKET);
            }
        }
    }

    // <vardecl> 
    private void vardecl() {
        match(tokenAtual.tipo); // Consome o tipo (int/string/ident)
        match(Token.Tipo.IDENT);
        vardeclResto();
    }

    // <constructdecl> → “constructor” <methodbody>
    private void constructdecl() {
        match(Token.Tipo.CONSTRUCTOR);
        methodbody();
    }

    // <methodbody> → “(” <paramlist> “)” <statement>
    private void methodbody() {
        match(Token.Tipo.LPAREN);
        paramlist();
        match(Token.Tipo.RPAREN);
        statement();
    }

    // <paramlist>
    private void paramlist() {
        if (isType()) {
            match(tokenAtual.tipo); // Tipo
            match(Token.Tipo.IDENT); // Nome
            // Arrays no parametro
            while (tokenAtual.tipo == Token.Tipo.LBRACKET) {
                match(Token.Tipo.LBRACKET);
                match(Token.Tipo.RBRACKET);
            }

            while (tokenAtual.tipo == Token.Tipo.COMMA) {
                match(Token.Tipo.COMMA);
                match(tokenAtual.tipo); // Tipo
                match(Token.Tipo.IDENT); // Nome
                while (tokenAtual.tipo == Token.Tipo.LBRACKET) {
                    match(Token.Tipo.LBRACKET);
                    match(Token.Tipo.RBRACKET);
                }
            }
        }
    }

    // <statement>
    private void statement() {
        if (tokenAtual.tipo == Token.Tipo.LBRACE) {
            match(Token.Tipo.LBRACE);
            statlist();
            match(Token.Tipo.RBRACE);
            //Só consome ; se tiver um 
            if (tokenAtual.tipo == Token.Tipo.SEMICOLON) match(Token.Tipo.SEMICOLON);

        } else if (tokenAtual.tipo == Token.Tipo.PRINT) {
            printstat();
            match(Token.Tipo.SEMICOLON);

        } else if (tokenAtual.tipo == Token.Tipo.READ) {
            readstat();
            match(Token.Tipo.SEMICOLON);

        } else if (tokenAtual.tipo == Token.Tipo.RETURN) {
            returnstat();
            match(Token.Tipo.SEMICOLON);

        } else if (tokenAtual.tipo == Token.Tipo.SUPER) {
            superstat();
            match(Token.Tipo.SEMICOLON);

        } else if (tokenAtual.tipo == Token.Tipo.IF) {
            ifstat();
            if (tokenAtual.tipo == Token.Tipo.SEMICOLON) match(Token.Tipo.SEMICOLON);

        } else if (tokenAtual.tipo == Token.Tipo.FOR) {
            forstat();
            if (tokenAtual.tipo == Token.Tipo.SEMICOLON) match(Token.Tipo.SEMICOLON);

        } else if (tokenAtual.tipo == Token.Tipo.BREAK) {
            match(Token.Tipo.BREAK);
            match(Token.Tipo.SEMICOLON);

        } else if (tokenAtual.tipo == Token.Tipo.SEMICOLON) {
            match(Token.Tipo.SEMICOLON);

        } else if (isType()) {
            if (tokenAtual.tipo == Token.Tipo.INT || tokenAtual.tipo == Token.Tipo.STRING) {
                vardecl();
                match(Token.Tipo.SEMICOLON);
            } else {
                match(Token.Tipo.IDENT); 
                if (tokenAtual.tipo == Token.Tipo.IDENT) {
                    vardeclResto(); 
                    match(Token.Tipo.SEMICOLON);
                } else {
                    atribstatResto();
                    match(Token.Tipo.SEMICOLON);
                }
            }
        } else {
            if (tokenAtual.tipo == Token.Tipo.IDENT) {
                 atribstat();
                 match(Token.Tipo.SEMICOLON);
            } else {
                erro("Comando não reconhecido.");
            }
        }
    }

    //<statlist> → <statement> [ <statlist> ]
    private void statlist() {
        // Enquanto não fechar o bloco }, continua lendo comandos
        while (tokenAtual.tipo != Token.Tipo.RBRACE && tokenAtual.tipo != Token.Tipo.EOF) {
            statement();
        }
    }

    //<ifstat>
    private void ifstat() {
        match(Token.Tipo.IF);
        match(Token.Tipo.LPAREN);
        expression();
        match(Token.Tipo.RPAREN);
        statement();
        if (tokenAtual.tipo == Token.Tipo.ELSE) {
            match(Token.Tipo.ELSE);
            statement();
        }
    }

    // <forstat>
    private void forstat() {
        match(Token.Tipo.FOR);
        match(Token.Tipo.LPAREN);
        //O for tem 3 partes opcionais: for(atrib; expr; atrib)
        if (tokenAtual.tipo != Token.Tipo.SEMICOLON) atribstat();
        match(Token.Tipo.SEMICOLON);
        
        if (tokenAtual.tipo != Token.Tipo.SEMICOLON) expression();
        match(Token.Tipo.SEMICOLON);
        
        if (tokenAtual.tipo != Token.Tipo.RPAREN) atribstat();
        match(Token.Tipo.RPAREN);
        statement();
    }

    // <printstat>
    private void printstat() {
        match(Token.Tipo.PRINT);
        expression();
    }

    // <readstat>
    private void readstat() {
        match(Token.Tipo.READ);
        lvalue();
    }

    // <returnstat>
    private void returnstat() {
        match(Token.Tipo.RETURN);
        expression();
    }

    // <superstat>
    private void superstat() {
        match(Token.Tipo.SUPER);
        match(Token.Tipo.LPAREN);
        arglist();
        match(Token.Tipo.RPAREN);
    }

    // <atribstat> → <lvalue> “=” ( <expression> | <alocexpression> )
    private void atribstat() {
        lvalue();
        match(Token.Tipo.ASSIGN);
        if (tokenAtual.tipo == Token.Tipo.NEW) {
            alocexpression();
        } else {
            expression();
        }
    }

    // Ajuda para quando já leu o primeiro ident no statement()
    private void atribstatResto() {
        lvalueResto(); // Termina de ler o lado esquerdo
        match(Token.Tipo.ASSIGN);
        if (tokenAtual.tipo == Token.Tipo.NEW) {
            alocexpression();
        } else {
            expression();
        }
    }

    // <lvalue> → “ident” ( “[”<expression> “]” | “.” “ident” [“(” <arglist> “)”] )*
    private void lvalue() {
        match(Token.Tipo.IDENT);
        lvalueResto();
    }

    private void lvalueResto() {
        while (tokenAtual.tipo == Token.Tipo.LBRACKET || tokenAtual.tipo == Token.Tipo.DOT) {
            if (tokenAtual.tipo == Token.Tipo.LBRACKET) {
                match(Token.Tipo.LBRACKET);
                expression();
                match(Token.Tipo.RBRACKET);
            } else {
                match(Token.Tipo.DOT);
                match(Token.Tipo.IDENT);
                // Chamada de método no lvalue .A gramática permite ident.ident(args)
                if (tokenAtual.tipo == Token.Tipo.LPAREN) {
                    match(Token.Tipo.LPAREN);
                    arglist();
                    match(Token.Tipo.RPAREN);
                }
            }
        }
    }

    // <alocexpression> → “new” ...
    private void alocexpression() {
        match(Token.Tipo.NEW);
        if (isType()) {
            match(tokenAtual.tipo); // Tipo do new
            if (tokenAtual.tipo == Token.Tipo.LBRACKET) {
                // new int[10]
                while (tokenAtual.tipo == Token.Tipo.LBRACKET) {
                    match(Token.Tipo.LBRACKET);
                    expression();
                    match(Token.Tipo.RBRACKET);
                }
            } else if (tokenAtual.tipo == Token.Tipo.LPAREN) {
                // new Pessoa()
                match(Token.Tipo.LPAREN);
                arglist();
                match(Token.Tipo.RPAREN);
            } else {
                erro("Esperava [ ou ( após o tipo no new.");
            }
        } else {
            erro("Esperava tipo após new.");
        }
    }

    // <arglist>
    private void arglist() {
        // Verifica se tem argumentos 
        if (tokenAtual.tipo != Token.Tipo.RPAREN) {
            expression();
            while (tokenAtual.tipo == Token.Tipo.COMMA) {
                match(Token.Tipo.COMMA);
                expression();
            }
        }
    }

    // Prioridade de Operadores
    // Ordem: expression -> numexpr -> term -> unaryexpr -> factor

    private void expression() {
        numexpr();
        // Operadores relacionais
        if (tokenAtual.tipo == Token.Tipo.LT || tokenAtual.tipo == Token.Tipo.GT || 
            tokenAtual.tipo == Token.Tipo.LE || tokenAtual.tipo == Token.Tipo.GE ||
            tokenAtual.tipo == Token.Tipo.ASSIGN || tokenAtual.tipo == Token.Tipo.NEQ) { 
            match(tokenAtual.tipo);
            numexpr();
        }
    }

    private void numexpr() {
        term();
        while (tokenAtual.tipo == Token.Tipo.PLUS || tokenAtual.tipo == Token.Tipo.MINUS) {
            match(tokenAtual.tipo);
            term();
        }
    }

    private void term() {
        unaryexpr();
        while (tokenAtual.tipo == Token.Tipo.MULT || tokenAtual.tipo == Token.Tipo.DIV || tokenAtual.tipo == Token.Tipo.MOD) {
            match(tokenAtual.tipo);
            unaryexpr();
        }
    }

    private void unaryexpr() {
        if (tokenAtual.tipo == Token.Tipo.PLUS || tokenAtual.tipo == Token.Tipo.MINUS) {
            match(tokenAtual.tipo);
        }
        factor();
    }

    private void factor() {
        if (tokenAtual.tipo == Token.Tipo.INT_CONST) {
            match(Token.Tipo.INT_CONST);
        } else if (tokenAtual.tipo == Token.Tipo.STRING_CONST) {
            match(Token.Tipo.STRING_CONST);
        } else if (tokenAtual.tipo == Token.Tipo.NULL) {
            match(Token.Tipo.NULL);
        } else if (tokenAtual.tipo == Token.Tipo.LPAREN) {
            match(Token.Tipo.LPAREN);
            expression();
            match(Token.Tipo.RPAREN);
        } else if (tokenAtual.tipo == Token.Tipo.IDENT) {
            // Pode ser variável ou chamada de função, o lvalue resolve isso
            lvalue();
        } else {
            erro("Esperava número, string, ident ou expressão.");
        }
    }
}