import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Main {
    public static void main(String[] args) {
        //Nomes das pastas principais onde ficaram os testes e onde serão criados os logs
        String pastaRaizTestes = "testes";
        String pastaRaizLogs = "logs";

        //Lista dos arquivos que movi para a pasta testes/lexicos
        String[] arquivosLexicos = {
            "lexico1.xpp", "lexico2.xpp", "lexico3.xpp", "lexico_erro1.xpp", "lexico_erro2.xpp"
        };
        // Função auxiliar pra rodar a lista na subpasta certa
        rodarBateriaDeTestes(pastaRaizTestes + "/lexicos", pastaRaizLogs + "/lexicos", arquivosLexicos);

        // Lista dos arquivos que movi para a pasta testes/sintaticos
        String[] arquivosSintaticos = {
            "sintatico1.xpp", "sintatico2.xpp", "sintatico3.xpp", "sintatico_erro1.xpp", "sintatico_erro2.xpp"
        };
        rodarBateriaDeTestes(pastaRaizTestes + "/sintaticos", pastaRaizLogs + "/sintaticos", arquivosSintaticos);
    }

    // Função que percorre a lista de arquivos e manda processar um por um
    private static void rodarBateriaDeTestes(String pastaEntrada, String pastaSaida, String[] arquivos) {
        // Garante que a pasta de logs/lexicos exista. Se não existir ela é criada.
        new File(pastaSaida).mkdirs();

        for (String arquivo : arquivos) {
            processarArquivo(pastaEntrada, pastaSaida, arquivo);
        }
    }

    // Função para ler o arquivo compilar e gerar o Log
    private static void processarArquivo(String pastaIn, String pastaOut, String nomeArquivo) {
        // Cria o caminho de entrada (ex: testes/lexicos/arquivo.xpp)
        Path caminhoEntrada = Paths.get(pastaIn, nomeArquivo);
        
        // Cria o caminho de saída (ex: logs/lexicos/arquivo.log)
        String nomeLog = nomeArquivo.replace(".xpp", ".log");
        Path caminhoSaida = Paths.get(pastaOut, nomeLog);

        System.out.println("Processando: " + caminhoEntrada);

        try (PrintWriter writer = new PrintWriter(new FileWriter(caminhoSaida.toFile()))) {
            writer.println("=== Analise Lexíca e Sintática da linguagem X++ ===");
            writer.println("Arquivo analisado: " + nomeArquivo);
            writer.println("-----------------------------------");
            writer.println("Analisador Léxico:");

            try {
                String codigo = Files.readString(caminhoEntrada);
                // Analise Lexica 
                AnalisadorLexico lexicoPrint = new AnalisadorLexico(codigo);
                Token t = lexicoPrint.nextToken();
                boolean erroLexicoEncontrado = false;

                while (t.tipo != Token.Tipo.EOF) {
                    writer.println(t.toString());
                    // Se achar erro léxico (caractere inválido, string aberta), marca o erro
                    if (t.tipo == Token.Tipo.ERROR) {
                        erroLexicoEncontrado = true;
                        writer.println(">>> ERRO LÉXICO NA LINHA " + t.linha + ": " + t.lexema);
                    }
                    t = lexicoPrint.nextToken();
                }
                writer.println(t.toString()); // Imprime o EOF

                writer.println("-----------------------------------");
                writer.println("Analisador Sintático:");

                if (erroLexicoEncontrado) {
                    writer.println("ERRO: O código contém erros léxicos, não é necessário a tentativa de análise sintática.");
                    System.out.println("  -> [FALHA LÉXICA] Log salvo em: " + caminhoSaida);
                } else {
                    // Analise Sintatica
                    // Cria novos analisadores para começar do zero
                    AnalisadorLexico lexicoSintatico = new AnalisadorLexico(codigo);
                    AnalisadorSintatico sintatico = new AnalisadorSintatico(lexicoSintatico);
                    
                    try {
                        sintatico.analisar();
                        writer.println("STATUS: SUCESSO");
                        writer.println("O código está sintaticamente correto.");
                        System.out.println("  -> [SUCESSO] Log salvo em: " + caminhoSaida);
                    } catch (RuntimeException e) {
                        writer.println("STATUS: ERRO SINTÁTICO");
                        writer.println(e.getMessage());
                        System.out.println("  -> [ERRO SINTÁTICO] Log salvo em: " + caminhoSaida);
                    }
                }

            } catch (IOException e) {
                writer.println("ERRO: Arquivo não encontrado em " + pastaIn);
                System.out.println("ERRO: O arquivo " + nomeArquivo + " não está na pasta " + pastaIn);
            }
            writer.println("===================================");

        } catch (IOException e) {
            System.out.println("Erro ao tentar escrever o log: " + e.getMessage());
        }
    }
}