package persistencia;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Demonstra streams brutos de bytes com FileOutputStream e FileInputStream.
 * Estes streams nao convertem tipos de dados; eles transferem apenas bytes.
 */
public class ExemploStreamsBytes {

    public static void main(String[] args) {
        secao1FileOutputStreamBasico();
        secao2RecriarVsAdicionar();
        secao3WriteByteArray();
        secao4LerBytePorByte();
        secao5LeituraComBuffer();
        secao6PonteiroDoArquivo();
        secao7TresFormasDeFechar();
        secao8Excecoes();
        secao9Motivacao();
    }

    private static void secao1FileOutputStreamBasico() {
        System.out.println("\n[1 - FileOutputStream basico]");
        File arquivo = Dados.arquivo("dados.dat");

        try (FileOutputStream fos = new FileOutputStream(arquivo)) {
            fos.write(79);
            fos.write(105);

            System.out.println("[GRAVANDO] Foram gravados os bytes 79 e 105.");
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        imprimirNumerosECaracteres(arquivo);
        System.out.println(
                "[EXPLICACAO] Um byte vale apenas um numero de 0 a 255;"
                + " a aparencia como 'O' depende da interpretacao/codificacao."
        );
    }

    private static void secao2RecriarVsAdicionar() {
        System.out.println("\n[2 - Recriar vs adicionar]");
        File arquivo = Dados.arquivo("dados.dat");

        try (FileOutputStream fos = new FileOutputStream(arquivo)) {
            fos.write(79);
            fos.write(105);

            System.out.println(
                    "[GRAVANDO] new FileOutputStream(file) recriou o arquivo;"
                    + " agora ele contem 79 e 105."
            );
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        imprimirArquivoComoNumeros(arquivo);

        try (FileOutputStream fos = new FileOutputStream(arquivo, true)) {
            fos.write(65);
            System.out.println(
                    "[GRAVANDO] new FileOutputStream(file, true) adicionou"
                    + " o byte 65 ('A') no final."
            );
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        imprimirArquivoComoNumeros(arquivo);
        System.out.println(
                "[EXPLICACAO] Sem true, o construtor abre em modo sobrescrever;"
                + " com true, usa append e preserva os bytes anteriores."
        );
    }

    private static void secao3WriteByteArray() {
        System.out.println("\n[3 - write(byte[]) com UTF-8]");
        File arquivo = Dados.arquivo("dados.dat");
        byte[] bytes = "Ola".getBytes(StandardCharsets.UTF_8);

        try (FileOutputStream fos = new FileOutputStream(arquivo)) {
            fos.write(bytes);
            System.out.println(
                    "[GRAVANDO] write(byte[]) gravou "
                    + bytes.length
                    + " bytes correspondentes a \"Ola\"."
            );
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        byte[] comAcento = "Ola".getBytes(StandardCharsets.UTF_8);
        byte[] ol = "Olá".getBytes(StandardCharsets.UTF_8);

        System.out.println(
                "[RESULTADO] \"Ola\" em UTF-8 tem "
                + comAcento.length
                + " bytes."
        );
        System.out.println(
                "[RESULTADO] \"Olá\" em UTF-8 tem "
                + ol.length
                + " bytes."
        );

        try (FileOutputStream fos = new FileOutputStream(arquivo)) {
            fos.write(ol);
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        imprimirNumerosECaracteres(arquivo);
        System.out.println(
                "[EXPLICACAO] Em UTF-8, 'á' ocupa 2 bytes: 0xC3 e 0xA1;"
                + " por isso o texto final tem mais bytes que caracteres."
        );
    }

    private static void secao4LerBytePorByte() {
        System.out.println("\n[4 - FileInputStream byte por byte]");
        File arquivo = Dados.arquivo("dados.dat");

        System.out.println("[LENDO] Estilo while(true):");

        try (FileInputStream fis = new FileInputStream(arquivo)) {
            while (true) {
                int dado = fis.read();

                if (dado != -1) {
                    System.out.print(dado + " ");
                } else {
                    break;
                }
            }

            System.out.println();
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        System.out.println("[LENDO] Estilo compacto:");

        try (FileInputStream fis = new FileInputStream(arquivo)) {
            int dado;

            while ((dado = fis.read()) != -1) {
                System.out.print(dado + " ");
            }

            System.out.println();
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        System.out.println(
                "[EXPLICACAO] read() retorna int e nao byte porque precisa representar"
                + " os 256 valores de um byte e tambem o valor -1."
        );
        System.out.println(
                "[EXPLICACAO] O byte 255 continua sendo 255; o fim do arquivo e -1,"
                + " sem ambiguidade."
        );
    }

    private static void secao5LeituraComBuffer() {
        System.out.println("\n[5 - read(byte[]) / readAllBytes / skip]");
        File arquivo = Dados.arquivo("dados.dat");

        try (FileInputStream fis = new FileInputStream(arquivo)) {
            byte[] buffer = new byte[3];
            int quantidade;

            while ((quantidade = fis.read(buffer)) != -1) {
                System.out.println(
                        "[LENDO] read(byte[]) retornou "
                        + quantidade
                        + " bytes."
                );

                for (int i = 0; i < quantidade; i++) {
                    System.out.print((buffer[i] & 0xff) + " ");
                }

                System.out.println();
            }
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        try (FileInputStream fis = new FileInputStream(arquivo)) {
            byte[] todos = fis.readAllBytes();

            System.out.println(
                    "[LENDO] readAllBytes() leu "
                    + todos.length
                    + " bytes."
            );
            imprimirBytes(todos);
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        try (FileInputStream fis = new FileInputStream(arquivo)) {
            long pulados = fis.skip(2);

            System.out.println(
                    "[RESULTADO] skip(2) pulou "
                    + pulados
                    + " bytes; o ponteiro passou para a posicao 2."
            );

            int dado = fis.read();
            System.out.println(
                    "[LENDO] Primeiro byte apos o skip = "
                    + dado
            );
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }
    }

    private static void secao6PonteiroDoArquivo() {
        System.out.println("\n[6 - Ponteiro do arquivo]");
        File arquivo = Dados.arquivo("dados.dat");

        System.out.println(
                "posicao: 0  1  2  3  4  5  ..."
        );
        System.out.println(
                "ponteiro: ^"
        );
        System.out.println(
                "[EXPLICACAO] O ponteiro comeca na posicao 0."
                + " Cada read() de sucesso avancou uma posicao."
        );

        try (FileInputStream fis = new FileInputStream(arquivo)) {
            int posicao = 0;
            int dado;

            while ((dado = fis.read()) != -1) {
                System.out.println(
                        "[PONTEIRO] antes= " + posicao
                        + " | read()= " + dado
                        + " | depois= " + (posicao + 1)
                );
                posicao++;
            }

            System.out.println(
                    "[PONTEIRO] fim do arquivo; read()= -1"
                    + " | ponteiro= " + posicao
            );
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }
    }

    private static void secao7TresFormasDeFechar() {
        System.out.println("\n[7 - Tres formas de fechar]");
        File arquivo = Dados.arquivo("dados.dat");

        System.out.println("[a - close() simples]");

        try {
            FileInputStream simples = new FileInputStream(arquivo);
            int dado = simples.read();
            simples.close();
            System.out.println(
                    "[RESULTADO] close simples leu o primeiro byte: "
                    + dado
            );
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }
        System.out.println(
                "[ATENCAO] close() simples no fim e perigoso:"
                + " uma excecao antes do close pode impedir a linha de ser executada."
        );

        System.out.println("[b - try/finally]");
        FileInputStream dentroFinally = null;

        try {
            dentroFinally = new FileInputStream(arquivo);
            dentroFinally.read();
            System.out.println(
                    "[RESULTADO] try/finally executou a leitura."
            );
        } catch (IOException excecao) {
            imprimirErro(excecao);
        } finally {
            try {
                if (dentroFinally != null) {
                    dentroFinally.close();
                    System.out.println(
                            "[FECHANDO] fis.close() executado no finally."
                    );
                }
            } catch (IOException excecao) {
                imprimirErro(excecao);
            }
        }

        System.out.println("[c - try-with-resources]");

        try (FileInputStream fis = new FileInputStream(arquivo)) {
            int dado = fis.read();
            System.out.println(
                    "[RESULTADO] try-with-resources leu o primeiro byte: "
                    + dado
            );
            System.out.println(
                    "[FECHANDO] fis sera fechado automaticamente ao sair do try."
            );
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        System.out.println(
                "[EXPLICACAO] O objeto declarado no try-with-resources deve"
                + " implementar java.lang.AutoCloseable."
        );
        System.out.println(
                "[EXPLICACAO] FileInputStream implementa Closeable,"
                + " que por sua vez estende AutoCloseable."
        );
    }

    // O close() explicito e necessario para provocar a leitura de stream fechado.
    @SuppressWarnings("try")
    private static void secao8Excecoes() {
        System.out.println("\n[8 - Excecoes]");

        System.out.println("[FileNotFoundException - entrada]");
        File inexistente = Dados.arquivo("nao-existe.dat");

        try {
            FileInputStream fis = new FileInputStream(inexistente);
            fis.close();
        } catch (java.io.FileNotFoundException excecao) {
            System.out.println(
                    "[EXCECAO] " + excecao.getClass().getName()
                    + " - " + excecao.getMessage()
            );
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        System.out.println("[FileNotFoundException - saida]");
        File pastaInexistente = Dados.arquivo("pasta-inexistente/saida.dat");

        try {
            FileOutputStream fos = new FileOutputStream(pastaInexistente);
            fos.close();
        } catch (java.io.FileNotFoundException excecao) {
            System.out.println(
                    "[EXCECAO] " + excecao.getClass().getName()
                    + " - " + excecao.getMessage()
            );
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        System.out.println("[IOException generica]");

        try (FileInputStream fis = new FileInputStream(Dados.arquivo("dados.dat"))) {
            fis.close();
            fis.read();
        } catch (IOException excecao) {
            System.out.println(
                    "[EXCECAO] " + excecao.getClass().getName()
                    + " - " + excecao.getMessage()
            );
        }

        System.out.println(
                "[EXPLICACAO] IOException e pai de FileNotFoundException;"
                + " ela representa falhas gerais de entrada/saida."
        );

        System.out.println("[SecurityException]");

        try {
            // Nao e facil provocar em um programa comum. Este lancamento
            // didatico mostra o tratamento de SecurityException sem depender
            // da configuracao do gerenciador de seguranca da JVM.
            throw new SecurityException("Exemplo didatico de acesso negado");
        } catch (SecurityException excecao) {
            System.out.println(
                    "[EXCECAO] " + excecao.getClass().getName()
                    + " - " + excecao.getMessage()
            );
        }

        System.out.println(
                "[EXPLICACAO] SecurityException e RuntimeException, portanto"
                + " nao precisa ser declarada ou capturada pelo compilador."
        );

        imprimirHierarquiaExcecoes();
    }

    private static void imprimirHierarquiaExcecoes() {
        /*
         Exception
           |
           +-- IOException                      (checked)
                 |
                 +-- FileNotFoundException       (checked)

         Exception
           |
           +-- RuntimeException                 (unchecked)
                 |
                 +-- SecurityException            (unchecked)

         Excecoes checked: o compilador obriga try/catch ou throws.
         Excecoes unchecked: RuntimeException nao precisa ser tratada pelo compilador.
        */
        System.out.println("[HIERARQUIA]");
        System.out.println("Exception");
        System.out.println("  +-- IOException (checked)");
        System.out.println("        +-- FileNotFoundException (checked)");
        System.out.println();
        System.out.println("Exception");
        System.out.println("  +-- RuntimeException (unchecked)");
        System.out.println("        +-- SecurityException (unchecked)");
        System.out.println(
                "[RESULTADO] IOException e FileNotFoundException sao checked;"
                + " SecurityException e unchecked."
        );
    }

    private static void secao9Motivacao() {
        System.out.println("\n[9 - Motivacao]");

        System.out.println(
                "[EXPLICACAO] Streams brutos nao sabem gravar um double;"
                + " write() aceita int ou byte[]."
        );

        /*
         Codigo que NAO compila:
         double preco = 89.90;
         FileOutputStream fos = new FileOutputStream(Dados.arquivo("dados.dat"));
         fos.write(preco);

         ERRO: write(int) nao pode receber double sem conversao.
         A solucao sera envolver o fluxo com DataOutputStream,
         que oferece writeDouble(preco).
        */

        System.out.println(
                "[RESULTADO] O exemplo double preco / write(preco) esta"
                + " comentado para nao quebrar a compilacao."
        );
        System.out.println(
                "[PROXIMO EXEMPLO] DataOutputStream encadeado fornece"
                + " writeDouble() e preserva o tipo do dado."
        );
    }

    private static void imprimirNumerosECaracteres(File arquivo) {
        try (FileInputStream fis = new FileInputStream(arquivo)) {
            int dado;
            System.out.print("[RESULTADO] numeros: ");

            while ((dado = fis.read()) != -1) {
                System.out.print(dado + " ");
            }

            System.out.println();
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        try (FileInputStream fis = new FileInputStream(arquivo)) {
            int dado;
            System.out.print("[RESULTADO] caracteres: ");

            while ((dado = fis.read()) != -1) {
                System.out.print("'" + (char) dado + "' ");
            }

            System.out.println();
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }
    }

    private static void imprimirArquivoComoNumeros(File arquivo) {
        try (FileInputStream fis = new FileInputStream(arquivo)) {
            int dado;
            System.out.print("[RESULTADO] arquivo em numeros: ");

            while ((dado = fis.read()) != -1) {
                System.out.print(dado + " ");
            }

            System.out.println();
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }
    }

    private static void imprimirBytes(byte[] bytes) {
        for (byte dado : bytes) {
            System.out.print((dado & 0xff) + " ");
        }

        System.out.println();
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
- - FileOutputStream.write(int) grava um byte, e write(byte[]) grava todos os bytes.
- - Sem append o arquivo e recriado; o segundo parametro true ativa append.
- - FileInputStream.read() retorna int para representar -1 no fim do arquivo.
- - read(byte[]) pode preencher parcialmente o buffer; readAllBytes() le tudo.
- - skip(n) avanca o ponteiro; o ponteiro avanca automaticamente a cada leitura.
- - Closeable deve ser fechado; try-with-resources exige AutoCloseable.
- - IOException e checked e pai de FileNotFoundException; SecurityException e unchecked.
*/
