# Compilador X++ - Trabalho Prático - Compiladores

> 🇺🇸 **English summary**
>
> **X++ Compiler** is a lexical and syntax analyzer for the X++ language (Delamaro, 2004), built for the Compilers course. The lexer turns the source code into tokens with line tracking, and the recursive descent parser validates the grammar, reporting the exact line and unexpected token for every error. It runs an automated suite of 10 test files and writes a log for each one.
>
> **Tech:** Java

## Descrição do Projeto
Este documento apresenta o Trabalho Prático da disciplina de Compiladores, feito por Miguel Fellipe de Souza Teixeira, desenvolvido como parte do curso de Engenharia de Computação do Instituto Federal de Minas Gerais de Bambuí (IFMG-Bambuí).

O projeto resultante é um **Compilador para a linguagem X++**, conforme especificada por Delamaro (2004), desenvolvido em Java. O software implementa as duas primeiras etapas de um compilador: a **Análise Léxica**, que transforma o código-fonte em uma sequência de tokens, e a **Análise Sintática**, que valida se essa sequência segue a gramática da linguagem utilizando a técnica de **Descida Recursiva**.

## Demonstração
A seguir, um exemplo de código X++ válido e o resultado gerado pelo compilador:

**Entrada** (`testes/sintaticos/sintatico1.xpp`):
```java
class Ponto {
    int x;
    int y;

    constructor(int a, int b) {
        x = a;
        y = b;
    }

    int getX() {
        return x;
    }
}
```

**Saída** (`logs/sintaticos/sintatico1.log`, resumida):
```text
=== Analise Lexíca e Sintática da linguagem X++ ===
Arquivo analisado: sintatico1.xpp
-----------------------------------
Analisador Léxico:
<CLASS, "class", Linha: 1>
<IDENT, "Ponto", Linha: 1>
<LBRACE, "{", Linha: 1>
<INT, "int", Linha: 2>
<IDENT, "x", Linha: 2>
<SEMICOLON, ";", Linha: 2>
...
-----------------------------------
Analisador Sintático:
STATUS: SUCESSO
O código está sintaticamente correto.
===================================
```

Quando o código contém um erro, o compilador informa a linha exata e o que era esperado. Por exemplo, para uma declaração com atribuição na mesma linha (`int x = 10;`), que a gramática do X++ não permite:
```text
Analisador Sintático:
STATUS: ERRO SINTÁTICO
Erro Sintático (Linha 3): Esperado: SEMICOLON, mas encontrado: ASSIGN no token =
```

## Funcionalidades Principais
O sistema inclui as seguintes mecânicas e recursos implementados:

* **Análise Léxica:** Leitura do código caractere por caractere, identificando palavras reservadas, identificadores, constantes numéricas, strings, operadores e pontuação. Espaços, tabulações, quebras de linha e comentários de linha única (`//`) são ignorados, e cada token é registrado com seu tipo, lexema e linha.
* **Análise Sintática por Descida Recursiva:** Cada regra da Gramática Livre de Contexto do X++ foi implementada como um método Java (`program()`, `classdecl()`, `statement()`, entre outros), validando declarações de classes, herança (`extends`), construtores, métodos, atributos, estruturas de controle (`if`, `else`, `for`, `break`) e expressões.
* **Tratamento de Erros:** Erros léxicos e sintáticos interrompem a análise imediatamente e são reportados com a linha exata e o token inesperado. A análise sintática só é executada se a análise léxica for bem-sucedida.
* **Bateria de Testes Automatizada:** O programa executa automaticamente 10 arquivos de teste (5 léxicos e 5 sintáticos, incluindo casos com erro) e gera um relatório de log para cada um, sem necessidade de interação do usuário.

## Arquitetura do Sistema

### Componentes Principais

#### Token.java
* **Enum `Tipo`:** Define todas as categorias de tokens da linguagem X++ (palavras reservadas, operadores, pontuação e constantes).
* Armazena o lexema (texto original) e o número da linha de cada token, para rastreio de erros.

#### AnalisadorLexico.java
* **Função `nextToken()`:** Lê o código caractere por caractere.
  * Ignora espaços em branco, tabulações e quebras de linha.
  * Trata comentários de linha única (`//`), ignorando o texto até o `\n`.
  * Identifica e classifica números, strings (com aspas), palavras reservadas e identificadores.

#### AnalisadorSintatico.java
* Implementa a Gramática Livre de Contexto da linguagem X++.
* **Função `match(Token.Tipo)`:** Verifica se o token atual é o esperado. Se for, avança para o próximo; se não, lança uma exceção de erro.
* **Funções `program()`, `classdecl()`, `statement()`, etc.:** Cada regra da gramática virou um método Java.
* **Tratamento de Erro:** Utiliza exceções para interromper a análise imediatamente ao encontrar uma falha, reportando a linha e o token inesperado.

#### Main.java
* Classe de automação e ponto de entrada do programa.
* Não requer interação do usuário: varre as pastas de teste predefinidas, instancia os analisadores para cada arquivo e grava os resultados em disco.
* Garante que a análise sintática só ocorra se a análise léxica for bem-sucedida.

### Estrutura de Diretórios
Para que o programa funcione corretamente, **mantenha a seguinte estrutura**:
```text
Compilador-xpp/
├── Main.java
├── Token.java
├── AnalisadorLexico.java
├── AnalisadorSintatico.java
├── README.md
├── testes/            (arquivos de entrada .xpp)
│   ├── lexicos/       (5 testes léxicos, 2 contendo erros)
│   └── sintaticos/    (5 testes sintáticos, 2 contendo erros)
└── logs/              (pasta onde os resultados são salvos)
    ├── lexicos/
    └── sintaticos/
```

## Entradas e Saídas

### Entrada
Arquivos de texto com extensão `.xpp` localizados na pasta `testes/`. O sistema espera **10 arquivos específicos** para a bateria de testes:
* **Léxicos:** `lexico1.xpp` a `lexico3.xpp` (válidos) e `lexico_erro1.xpp` / `lexico_erro2.xpp`
* **Sintáticos:** `sintatico1.xpp` a `sintatico3.xpp` (válidos) e `sintatico_erro1.xpp` / `sintatico_erro2.xpp`

### Saída
Arquivos de texto com extensão `.log` gerados na pasta `logs/`. Conteúdo de cada log:
1. Listagem completa dos tokens identificados (Tipo, Lexema e Linha).
2. Resultado da Análise Sintática (SUCESSO ou ERRO com mensagem detalhada).

## Tecnologias Utilizadas
* **Linguagem de Programação:** Java (JDK 8 ou superior)
* **Técnica de Análise Sintática:** Descida Recursiva
* **Entrada:** Arquivos de código-fonte `.xpp`
* **Saída:** Relatórios de log `.log`

## Instalação e Execução
Para rodar este projeto localmente, é necessário ter instalado o **Java Development Kit (JDK) 8 ou superior**. O projeto funciona em Windows, Linux e macOS.

### Opção 1: Via Terminal
1. Abra o Terminal (Linux/Mac) ou CMD/PowerShell (Windows) e navegue até a pasta raiz do projeto (onde estão os arquivos `.java`).
2. Compile o código-fonte:
   ```bash
   javac *.java
   ```
3. Execute o compilador X++:
   ```bash
   java Main
   ```
4. Verifique a saída no console. O programa indicará o caminho dos logs gerados.

### Opção 2: Via Visual Studio Code
1. Certifique-se de ter o **Extension Pack for Java** instalado.
2. Abra a pasta do projeto no VS Code (*Arquivo > Abrir Pasta*).
   > **Importante:** não abra apenas o arquivo solto, abra a pasta inteira.
3. Abra o arquivo `Main.java` e pressione **F5** ou clique no botão **Run** (Rodar o código).
4. Os arquivos de log serão gerados automaticamente na pasta `logs/`.

## Autor
* Miguel Fellipe de Souza Teixeira
---
*Trabalho desenvolvido para a disciplina de Compiladores - IFMG Campus Bambuí, 2026.*
