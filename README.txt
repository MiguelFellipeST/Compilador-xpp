========================================================================
             TRABALHO PRÁTICO DE COMPILADORES - IFMG BAMBUÍ
             Analisador Léxico e Sintático para Linguagem X++
========================================================================

Aluno: Miguel Fellipe de Souza Teixeira
Data: 09/01/2026
Disciplina: Compiladores
------------------------------------------------------------------------
DESCRIÇÃO GERAL
------------------------------------------------------------------------
Este software implementa um compilador para a linguagem X++,
conforme especificado por Delamaro (2004). O projeto é composto por:

1. Analisador Léxico: Identifica tokens, ignora espaços/comentários e 
   conta linhas.
2. Analisador Sintático: Valida a gramática usando a técnica de 
   Descida Recursiva .

O sistema processa automaticamente uma bateria de testes e gera relatórios
de LOG indicando sucesso ou a linha exata de erros encontrados.

------------------------------------------------------------------------
PRÉ-REQUISITOS
------------------------------------------------------------------------
- Java Development Kit (JDK) instalado (versão 8 ou superior).
- Sistema Operacional: Windows, Linux ou macOS.

------------------------------------------------------------------------
ESTRUTURA DE DIRETÓRIOS OBRIGATÓRIA
------------------------------------------------------------------------
Para que o programa funcione corretamente, mantenha a seguinte estrutura:

/Trabalho_Pratico_de_Compiladores_Miguel_Teixeira
  |-- *.java                  (Os 4 arquivos de código fonte)
  |-- README.txt              (Este arquivo, descrição)
  |
  |-- testes/                 (Pasta com os arquivos de entrada .xpp)
  |     |-- lexicos/          (5 testes léxicose em xpp(Contento erro em 2))
  |     |-- sintaticos/       (5 testes sintáticos em xpp (Contento erro em 2))
  |
  |-- logs/                   (Pasta onde os resultados serão salvos)

------------------------------------------------------------------------
COMO COMPILAR E EXECUTAR (WINDOWS / LINUX / MACOS)
------------------------------------------------------------------------

--- OPÇÃO 1: VIA TERMINAL ---

Passo 1: Abra o Terminal (Linux/Mac) ou CMD/PowerShell (Windows)
         e navegue até a pasta raiz do projeto (onde estão os .java).

Passo 2: Compile o código fonte com o comando:
         javac *.java

Passo 3: Execute o compilador X++:
         java Main

Passo 4: Verifique a saída no console. O programa indicará o caminho
         dos logs gerados 


--- OPÇÃO 2: VIA VISUAL STUDIO CODE (VS CODE) ---

Passo 1: Certifique-se de ter o "Extension Pack for Java" instalado.

Passo 2: Abra a pasta do projeto no VS Code (Arquivo > Abrir Pasta).
         *Importante: Não abra apenas o arquivo solto, abra a pasta inteira.*

Passo 3: Abra o arquivo "Main.java" e tecle F5 ou clique no botão "Run" (Rodar o código).

Passo 4: Os arquivos de log serão gerados automaticamente na pasta "logs".


------------------------------------------------------------------------
ENTRADAS E SAÍDAS
------------------------------------------------------------------------
[ENTRADA]
Arquivos de texto com extensão .xpp localizados na pasta 'testes'.
O sistema espera 10 arquivos específicos para a bateria de testes:
- Léxicos: lexico1.xpp a lexico3.xpp (válidos) e lexico_erro1/2.xpp
- Sintáticos: sintatico1.xpp a sintatico3.xpp (válidos) e sintatico_erro1/2.xpp

[SAÍDA]
Arquivos de texto com extensão .log gerados na pasta 'logs'.
Conteúdo do Log:
1. Listagem completa dos Tokens identificados (Tipo, Lexema e Linha).
2. Resultado da Análise Sintática (SUCESSO ou ERRO com mensagem detalhada).

------------------------------------------------------------------------
DOCUMENTAÇÃO DAS CLASSES E FUNÇÕES
------------------------------------------------------------------------

A. Token.java
   - Enum 'Tipo': Define todas as categorias de tokens da linguagem X++
     (palavras reservadas, operadores, pontuação, constantes).
   - Armazena o lexema (texto original) e o número da linha para rastreio
     de erros.

B. AnalisadorLexico.java
   - Função 'nextToken()':Lê o código caractere por
     caractere.
     - Ignora espaços em branco, tabulações e quebras de linha.
     - Trata comentários de linha única (//), ignorando o texto até o \n.
     - Identifica e classifica números, strings (com aspas), palavras
       reservadas e identificadores.

C. AnalisadorSintatico.java
   - Implementa a Gramática Livre de Contexto da linguagem X++.
   - Função 'match(Token.Tipo)': Verifica se o token atual é o esperado.
     Se for, avança para o próximo. Se não, lança exceção de erro.
   - Funções 'program()', 'classdecl()', 'statement()', etc.: Cada
     regra da gramática virou um método Java.
   - Tratamento de Erro: Utiliza exceções para interromper a análise
     imediatamente ao encontrar uma falha, reportando a linha e o token
     inesperado.

D. Main.java
   - Classe de automação.
   - Não requer interação do usuário. Ela varre as pastas de teste
     predefinidas, instância os analisadores para cada arquivo e
     grava os resultados em disco.
   - Garante que a análise sintática só ocorra se a léxica for bem sucedida.
========================================================================