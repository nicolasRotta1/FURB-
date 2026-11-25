package persistencia;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Demonstra leitura, escrita, locale e codificacao em arquivos texto.
 */
public class ExemploArquivoTexto {

    public static void main(String[] args) {
        secao1PrintWriter();
        secao2SeparadoresDeLinha();
        secao3LocaleDecimal();
        secao4MetodosScanner();
        secao5LerArquivoInteiro();
        secao6AlterarLinha();
        secao7Codificacao();
        secao8CompararTamanho();
    }

    private static void secao1PrintWriter() {
        System.out.println("\n[1 - Metodos do PrintWriter]");
        File arquivo =
                Dados.arquivo("printwriter-demo.txt");

        try (PrintWriter pw =
                     new PrintWriter(arquivo)) {
            pw.println("Linha com println");
            pw.print(true);
            pw.print(" | ");
            pw.printf(
                    Locale.US,
                    "Preco: %20.2f",
                    1234.5
            );
            pw.println();

            if (pw.checkError()) {
                throw new IOException("Falha ao gravar o arquivo de exemplo.");
            }
        } catch (IOException excecao) {
            imprimirErro(excecao);
            return;
        }

        try (Scanner sc =
                     new Scanner(arquivo, "UTF-8")) {
            while (sc.hasNextLine()) {
                System.out.println(
                        "[RESULTADO] " + sc.nextLine()
                );
            }
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        System.out.println(
                "[EXPLICACAO] println adiciona linha,"
                + " print nao adiciona quebra,"
                + " printf aplica formatacao."
        );
    }

    private static void secao2SeparadoresDeLinha() {
        System.out.println("\n[2 - Separadores de linha]");

        System.out.print("[RESULTADO] println usou: ");

        for (byte dado :
                System.lineSeparator().getBytes(
                        StandardCharsets.US_ASCII
                )) {
            System.out.printf("%02X ", dado & 0xff);
        }

        System.out.println();
        System.out.println(
                "[RESULTADO] System.lineSeparator() = "
                + repr(System.lineSeparator())
        );

        /*
         Sistema      Separador
         Windows      \r\n
         Linux        \n
         macOS        \n
        */

        System.out.println(
                "[TABELA] Windows=\\r\\n | Linux=\\n | macOS=\\n"
        );
        System.out.println(
                "[EXPLICACAO] O tamanho usa um byte a mais por linha no Windows"
                + " quando o arquivo usa \\r\\n."
        );

        File lf =
                Dados.arquivo("linha-lf.txt");
        File crlf =
                Dados.arquivo("linha-crlf.txt");

        try (PrintWriter pw =
                     new PrintWriter(lf, "UTF-8")) {
            pw.print("A" + "\n");
            if (pw.checkError()) {
                throw new IOException("Falha ao gravar o arquivo LF.");
            }
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        try (PrintWriter pw =
                     new PrintWriter(crlf, "UTF-8")) {
            pw.print("A" + "\r\n");
            if (pw.checkError()) {
                throw new IOException("Falha ao gravar o arquivo CRLF.");
            }
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        System.out.println(
                "[RESULTADO] arquivo LF length() = "
                + lf.length()
                + " byte"
        );
        System.out.println(
                "[RESULTADO] arquivo CRLF length() = "
                + crlf.length()
                + " bytes"
        );
    }

    private static String repr(String texto) {
        if ("\r\n".equals(texto)) {
            return "\\r\\n";
        }

        if ("\n".equals(texto)) {
            return "\\n";
        }

        return texto;
    }

    private static void secao3LocaleDecimal() {
        System.out.println("\n[3 - Armadilha do Locale]");

        StringBuilder ponto =
                new StringBuilder();
        StringBuilder virgula =
                new StringBuilder();

        java.util.Formatter formatoPonto =
                new java.util.Formatter(
                        ponto,
                        Locale.US
                );
        formatoPonto.format("%.2f", 89.90);
        formatoPonto.close();

        java.util.Formatter formatoVirgula =
                new java.util.Formatter(
                        virgula,
                        Locale.forLanguageTag("pt-BR")
                );
        formatoVirgula.format("%.2f", 89.90);
        formatoVirgula.close();

        System.out.println(
                "[RESULTADO] Locale.US printf = "
                + ponto
        );
        System.out.println(
                "[RESULTADO] pt-BR printf = "
                + virgula
        );

        try (Scanner sc =
                     new Scanner("89.90")) {
            sc.useLocale(Locale.US);
            double valor =
                    sc.nextDouble();

            System.out.println(
                    "[RESULTADO] Scanner.nextDouble() US = "
                    + valor
            );
        } catch (InputMismatchException excecao) {
            imprimirErro(excecao);
        }

        try (Scanner sc =
                     new Scanner("89,90")) {
            sc.useLocale(Locale.forLanguageTag("pt-BR"));
            double valor =
                    sc.nextDouble();

            System.out.println(
                    "[RESULTADO] Scanner.nextDouble() pt-BR = "
                    + valor
            );
        } catch (InputMismatchException excecao) {
            imprimirErro(excecao);
        }

        // ERRADO: Double.parseDouble nao aceita separador localizado.
        try {
            Double.parseDouble("89,90");
        } catch (NumberFormatException excecao) {
            System.out.println(
                    "[ERRADO] " + excecao.getClass().getSimpleName()
                    + " - " + excecao.getMessage()
            );
        }

        // CERTO: o formato do arquivo usa ponto.
        double certo =
                Double.parseDouble("89.90");

        System.out.println(
                "[CERTO] Double.parseDouble(\"89.90\") = "
                + certo
        );
        System.out.println(
                "[FIX] new Scanner(file).useLocale(Locale.US)"
                + " evita ambiguidade de ponto e virgula."
        );
    }

    private static void secao4MetodosScanner() {
        System.out.println("\n[4 - Metodos do Scanner]");
        String conteudo =
                "Mouse 10 89.90 20";

        try (Scanner sc =
                     new Scanner(conteudo)) {
            sc.useLocale(Locale.US);

            System.out.println(
                    "[next] " + sc.next()
            );
            System.out.println(
                    "[nextInt] " + sc.nextInt()
            );
            System.out.println(
                    "[nextDouble] " + sc.nextDouble()
            );
            System.out.println(
                    "[hasNext] " + sc.hasNext()
            );
            System.out.println(
                    "[hasNextInt] " + sc.hasNextInt()
            );
            System.out.println(
                    "[hasNextLine] " + sc.hasNextLine()
            );

            if (sc.hasNext()) {
                System.out.println(
                        "[RESULTADO] ultimo token = "
                        + sc.next()
                );
            }
        }

        /*
         ERRADO:
         int codigo = sc.nextInt();
         sc.nextLine();

         nextInt le apenas o numero e deixa o separador de linha.
         A chamada nextLine seguinte le a quebra residual em vez da linha desejada.

         CERTO:
         int codigo = sc.nextInt();
         sc.nextLine();
         sc.nextLine();

         Outra forma simples e ler a linha inteira e usar split/parse.
        */

        System.out.println(
                "[ERRADO] nextInt() deixa o '\\n';"
                + " o proximo nextLine() pode ler uma linha vazia."
        );
        System.out.println(
                "[CERTO] Depois de nextInt(), descarte a quebra"
                + " ou use nextLine() e parse o conteudo."
        );

        try (Scanner sc =
                     new Scanner("10\nMouse sem fio\n")) {
            int codigo =
                    sc.nextInt();
            sc.nextLine();
            String descricao =
                    sc.nextLine();

            System.out.println(
                    "[CERTO] codigo="
                    + codigo
                    + " descricao="
                    + descricao
            );
        }
    }

    private static void secao5LerArquivoInteiro() {
        System.out.println("\n[5 - Ler arquivo inteiro]");

        ArquivoTextoDireto arquivo =
                new ArquivoTextoDireto("leitura-toda.txt");

        try {
            List<Produto> produtos =
                    new ArrayList<Produto>();
            produtos.add(new Produto(10, "Mouse sem fio", 89.90));
            produtos.add(new Produto(20, "Teclado mecanico", 249.00));
            produtos.add(
                    new Produto(30, "Monitor 24 polegadas", 899.99)
            );

            arquivo.gravar(produtos);

            File fisico =
                    Dados.arquivo("leitura-toda.txt");

            try (Scanner sc =
                         new Scanner(fisico, "UTF-8")) {
                sc.useLocale(Locale.US);

                while (sc.hasNext()) {
                    System.out.println(
                            "[LINHA] " + sc.nextLine()
                    );
                }
            }
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }
    }

    private static void secao6AlterarLinha() {
        System.out.println("\n[6 - Alterar linha no meio]");
        File arquivo =
                Dados.arquivo("alterar-texto.txt");

        try {
            Files.write(
                    arquivo.toPath(),
                    (
                            "10;Mouse sem fio;89.9\n"
                            + "20;Teclado mecanico;249.0\n"
                            + "30;Monitor 24 polegadas;899.99\n"
                    ).getBytes(StandardCharsets.UTF_8)
            );
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        try {
            List<String> linhas =
                    Files.readAllLines(
                            arquivo.toPath(),
                            StandardCharsets.UTF_8
                    );

            System.out.println("[ANTES]");

            for (String linha : linhas) {
                System.out.println("[LINHA] " + linha);
            }

            linhas.set(
                    1,
                    "20;Teclado mecanico gamer;299.90"
            );

            // Arquivos texto nao permitem seek por tamanho fixo.
            // A gravacao recrea o arquivo apos alterar a List em memoria.
            Files.write(
                    arquivo.toPath(),
                    linhas,
                    StandardCharsets.UTF_8
            );

            System.out.println("[DEPOIS]");

            for (String linha :
                    Files.readAllLines(
                            arquivo.toPath(),
                            StandardCharsets.UTF_8
                    )) {
                System.out.println("[LINHA] " + linha);
            }
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }
    }

    private static void secao7Codificacao() {
        System.out.println("\n[7 - Mapa e codificacao]");
        File arquivo =
                Dados.arquivo("acentos.txt");
        String texto =
                "áéíóúç!";

        try (PrintWriter pw =
                     new PrintWriter(
                             arquivo.getPath(),
                             "UTF-8"
                     )) {
            pw.println(texto);
            if (pw.checkError()) {
                throw new IOException("Falha ao gravar texto UTF-8.");
            }
        } catch (IOException excecao) {
            imprimirErro(excecao);
            return;
        }

        try (Scanner sc =
                     new Scanner(arquivo, "UTF-8")) {
            if (sc.hasNextLine()) {
                System.out.println(
                        "[CERTO UTF-8] " + sc.nextLine()
                );
            }
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        try (Scanner sc =
                     new Scanner(arquivo, "ISO-8859-1")) {
            if (sc.hasNextLine()) {
                System.out.println(
                        "[ERRADO ISO-8859-1] " + sc.nextLine()
                );
            }
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        byte[] euroUtf8 =
                "€".getBytes(StandardCharsets.UTF_8);
        byte[] euroUtf16 =
                "€".getBytes(StandardCharsets.UTF_16BE);

        System.out.print("[HEX] \"€\" UTF-8 = ");
        imprimirHex(euroUtf8);

        System.out.print("[HEX] \"€\" UTF-16BE = ");
        imprimirHex(euroUtf16);

        System.out.println(
                "[EXPLICACAO] Mapa de caracteres: Unicode;"
                + " codificacoes: UTF-8, UTF-16, UTF-32."
        );
        System.out.println(
                "[EXPLICACAO] US-ASCII e ISO-8859-1 sao mapas/codificacoes"
                + " com suporte limitado a caracteres."
        );
        System.out.println(
                "[EXPLICACAO] Java 18 usa UTF-8 como default em muitas APIs,"
                + " mas definir codificacao evita dependência do sistema."
        );
    }

    private static void imprimirHex(byte[] bytes) {
        for (byte dado : bytes) {
            System.out.printf("%02X ", dado & 0xff);
        }

        System.out.println();
    }

    private static void secao8CompararTamanho() {
        System.out.println("\n[8 - Texto x binario]");
        ArquivoTextoDireto texto =
                new ArquivoTextoDireto("produtos-legivel.txt");
        ArquivoBinarioDireto binario =
                new ArquivoBinarioDireto("produtos-legivel.bin");

        try {
            List<Produto> produtos =
                    new ArrayList<Produto>();
            produtos.add(new Produto(10, "Mouse sem fio", 89.90));
            produtos.add(new Produto(20, "Teclado mecanico", 249.00));
            produtos.add(
                    new Produto(30, "Monitor 24 polegadas", 899.99)
            );

            texto.gravar(produtos);
            binario.gravar(produtos);

            File arquivoTexto =
                    Dados.arquivo("produtos-legivel.txt");
            File arquivoBinario =
                    Dados.arquivo("produtos-legivel.bin");

            System.out.println(
                    "[RESULTADO] Texto legivel:"
            );

            try (Scanner sc =
                         new Scanner(
                                 arquivoTexto,
                                 "UTF-8"
                         )) {
                while (sc.hasNextLine()) {
                    System.out.println(
                            "[LINHA] " + sc.nextLine()
                    );
                }
            }

            System.out.println(
                    "[RESULTADO] texto length() = "
                    + arquivoTexto.length()
                    + " bytes"
            );
            System.out.println(
                    "[RESULTADO] binario length() = "
                    + arquivoBinario.length()
                    + " bytes"
            );
            System.out.println(
                    "[TRADE-OFF] Texto e legivel para humanos;"
                    + " binario registra tipos com tamanho fixo"
                    + " e costuma ser mais eficiente."
            );
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }
    }

    private static void imprimirErro(Exception excecao) {
        System.out.println(
                "[ERRO] " + excecao.getClass().getSimpleName()
                + " - " + excecao.getMessage()
        );
    }
}

/*
RESUMO PARA A PROVA
- - PrintWriter oferece println(), print(), printf() e e criado em codificacao especifica.
- - println() usa o separador da plataforma por meio da JVM.
- - Locale afeta printf() e Scanner.nextDouble(); use ponto para o formato persistido.
- - Double.parseDouble("texto") aceita ponto e lanca NumberFormatException para virgula.
- - nextInt() deixa a quebra residual; descarte-a ou leia nextLine() por linha.
- - Texto no meio exige ler tudo, alterar em memoria e recriar o arquivo.
- - UTF-8 deve ser usado explicitamente em PrintWriter e Scanner.
- - Texto e legivel; binario normalmente ocupa menos bytes para tipos fixos.
*/
