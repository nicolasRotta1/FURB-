package persistencia;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Demonstra a persistencia de tipos primitivos e String em arquivos binarios.
 * DataOutputStream e DataInputStream encadeiam-se com streams brutos de bytes.
 */
public class ExemploDataStreams {

    public static void main(String[] args) {
        secao1Encadeamento();
        secao2Escrita();
        secao3Leitura();
        secao4OrdemErrada();
        secao5TabelaTamanhos();
        secao6VariosRegistros();
        secao7FechamentoExterno();
        secao8IndependenciaDeMaquina();
    }

    private static void secao1Encadeamento() {
        System.out.println("\n[1 - Encadeamento]");

        /*
         Disco <== FileOutputStream <== DataOutputStream <== Memoria

         Para leitura a direcao do fluxo e:
         Memoria ==> DataInputStream ==> FileInputStream ==> Disco

         O DataOutputStream adiciona metodos como writeDouble(), writeBoolean()
         e writeUTF() ao fluxo de bytes fornecido pelo FileOutputStream.
        */

        System.out.println(
                "[DIAGRAMA] Disco <== FileOutputStream"
                + " <== DataOutputStream <== Memoria"
        );
        System.out.println(
                "[DIAGRAMA] Disco ==> FileInputStream"
                + " ==> DataInputStream ==> Memoria"
        );

        File arquivo =
                Dados.arquivo("encadeamento.bin");

        try (FileOutputStream fos =
                     new FileOutputStream(arquivo);
             DataOutputStream dos =
                     new DataOutputStream(fos)) {
            // Explicitamente encadeado em duas linhas:
            // o DataOutputStream escreve acima do FileOutputStream.
            dos.writeUTF("duas linhas");

            System.out.println(
                    "[GRAVANDO] Encadeamento explicito: "
                    + "FileOutputStream -> DataOutputStream"
            );
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        File arquivoUmaLinha =
                Dados.arquivo("encadeamento-uma-linha.bin");

        try (DataOutputStream dos =
                     new DataOutputStream(
                             new FileOutputStream(arquivoUmaLinha))) {
            dos.writeUTF("uma linha");

            System.out.println(
                    "[GRAVANDO] Try-with-resources com encadeamento em uma linha."
            );
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }
    }

    private static void secao2Escrita() {
        System.out.println("\n[2 - Escrita]");
        File arquivo =
                Dados.arquivo("primitivos.bin");

        try (FileOutputStream fos =
                     new FileOutputStream(arquivo);
             DataOutputStream dos =
                     new DataOutputStream(fos)) {
            dos.writeDouble(100.0);
            dos.writeBoolean(true);
            dos.writeUTF("FURB");

            System.out.println(
                    "[GRAVANDO] double=100.0, boolean=true,"
                    + " UTF=\"FURB\""
            );
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        System.out.println(
                "[RESULTADO] length() = "
                + arquivo.length()
                + " bytes"
        );
        System.out.println("[HEXADECIMAL]");
        Dados.imprimirHex(arquivo);

        /*
         40 59 00 00 00 00 00 00 = 8 bytes do double 100.0
         01                         = 1 byte do boolean true
         00 04                      = 2 bytes indicam 4 caracteres em UTF
         46 55 52 42                = 4 bytes da palavra "FURB"

         8 bytes + 1 byte + 2 bytes + 4 bytes = 15 bytes.
        */

        System.out.println(
                "[INTERPRETACAO] 8 bytes double + 1 byte boolean"
                + " + 2 bytes de tamanho UTF + 4 bytes FURB = 15 bytes."
        );
    }

    private static void secao3Leitura() {
        System.out.println("\n[3 - Leitura na mesma ordem]");
        File arquivo =
                Dados.arquivo("primitivos.bin");

        try (FileInputStream fis =
                     new FileInputStream(arquivo);
             DataInputStream dis =
                     new DataInputStream(fis)) {
            double valorDouble =
                    dis.readDouble();
            boolean valorBoolean =
                    dis.readBoolean();
            String texto =
                    dis.readUTF();

            System.out.println(
                    "[LENDO] readDouble = " + valorDouble
            );
            System.out.println(
                    "[LENDO] readBoolean = " + valorBoolean
            );
            System.out.println(
                    "[LENDO] readUTF = " + texto
            );
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }
    }

    private static void secao4OrdemErrada() {
        System.out.println("\n[4 - ERRADO: leitura em ordem diferente]");
        File arquivo =
                Dados.arquivo("primitivos.bin");

        // ERRADO: readInt() interpreta os primeiros 4 bytes do layout
        // como um inteiro, mas esses bytes pertencem ao double.
        // O tipo nao esta armazenado no arquivo junto com o valor.
        try (DataInputStream dis =
                     new DataInputStream(
                             new FileInputStream(arquivo))) {
            int lixo = dis.readInt();

            System.out.println(
                    "[RESULTADO] ERRADO: readInt() interpretou lixo = "
                    + lixo
            );
        } catch (IOException excecao) {
            System.out.println(
                    "[EXCECAO] " + excecao.getClass().getName()
                    + " - " + excecao.getMessage()
            );
        }

        // CERTO: a leitura deve repetir exatamente o layout
        // double, boolean e UTF usado na gravacao.
        try (DataInputStream dis =
                     new DataInputStream(
                             new FileInputStream(arquivo))) {
            double certoDouble =
                    dis.readDouble();
            boolean certoBoolean =
                    dis.readBoolean();
            String certoTexto =
                    dis.readUTF();

            System.out.println(
                    "[RESULTADO] CERTO: "
                    + certoDouble
                    + ", "
                    + certoBoolean
                    + ", "
                    + certoTexto
            );
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        System.out.println(
                "[EXPLICACAO] O arquivo guarda somente bytes;"
                + " o programa precisa conhecer e respeitar o layout."
        );
    }

    private static void secao5TabelaTamanhos() {
        System.out.println("\n[5 - Tabela de tamanhos]");

        /*
         Metodo       Tamanho gravado
         writeByte    1 byte
         writeShort   2 bytes
         writeChar    2 bytes
         writeInt     4 bytes
         writeLong    8 bytes
         writeFloat   4 bytes
         writeDouble  8 bytes
         writeBoolean 1 byte
         writeUTF     2 bytes de tamanho + n bytes dos caracteres
        */

        System.out.println(
                "[TABELA] writeByte=1 | writeShort=2"
                + " | writeChar=2 | writeInt=4"
        );
        System.out.println(
                "[TABELA] writeLong=8 | writeFloat=4"
                + " | writeDouble=8 | writeBoolean=1"
        );
        System.out.println(
                "[TABELA] writeUTF=2+n bytes"
        );

        File texto1234 =
                Dados.arquivo("texto-1234.txt");

        try (FileOutputStream fos =
                     new FileOutputStream(texto1234)) {
            byte[] texto =
                    "1234".getBytes(StandardCharsets.UTF_8);
            fos.write(texto);
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        System.out.println(
                "[COMPARACAO] texto \"1234\" length() = "
                + texto1234.length()
                + " bytes"
        );

        File inteiro1234 =
                Dados.arquivo("inteiro-1234.bin");

        try (DataOutputStream dos =
                     new DataOutputStream(
                             new FileOutputStream(inteiro1234))) {
            dos.writeInt(1234);
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        System.out.println(
                "[COMPARACAO] binario int 1234 length() = "
                + inteiro1234.length()
                + " bytes"
        );

        File textoGrande =
                Dados.arquivo("texto-1234567890.txt");

        try (FileOutputStream fos =
                     new FileOutputStream(textoGrande)) {
            byte[] texto =
                    "1234567890".getBytes(StandardCharsets.UTF_8);
            fos.write(texto);
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        System.out.println(
                "[COMPARACAO] texto \"1234567890\" length() = "
                + textoGrande.length()
                + " bytes"
        );

        File inteiroGrande =
                Dados.arquivo("inteiro-1234567890.bin");

        try (DataOutputStream dos =
                     new DataOutputStream(
                             new FileOutputStream(inteiroGrande))) {
            dos.writeInt(1234567890);
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        System.out.println(
                "[COMPARACAO] binario int 1234567890 length() = "
                + inteiroGrande.length()
                + " bytes"
        );
        System.out.println(
                "[EXPLICACAO] Como texto o numero cresce com a quantidade"
                + " de digitos; como int binario sempre ocupa 4 bytes."
        );
    }

    private static void secao6VariosRegistros() {
        System.out.println("\n[6 - Arquivo com varios registros]");
        File arquivo =
                Dados.arquivo("produtos-dados.bin");

        try (DataOutputStream dos =
                     new DataOutputStream(
                             new FileOutputStream(arquivo))) {
            dos.writeInt(10);
            dos.writeUTF("Mouse sem fio");
            dos.writeDouble(89.90);

            dos.writeInt(20);
            dos.writeUTF("Teclado mecanico");
            dos.writeDouble(249.00);

            dos.writeInt(30);
            dos.writeUTF("Monitor 24 polegadas");
            dos.writeDouble(899.99);

            System.out.println(
                    "[GRAVANDO] Tres registros no layout"
                    + " int codigo, UTF descricao, double preco."
            );
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        // DataInputStream nao possui hasNext().
        // A tecnica idiomatica e ler em loop e interromper ao capturar
        // EOFException, que indica que nao existem mais registros completos.
        try (DataInputStream dis =
                     new DataInputStream(
                             new FileInputStream(arquivo))) {
            System.out.println("[LENDO] Registros:");

            while (true) {
                try {
                    int codigo =
                            dis.readInt();
                    String descricao =
                            dis.readUTF();
                    double preco =
                            dis.readDouble();

                    System.out.println(
                            "[REGISTRO] "
                            + codigo
                            + " - "
                            + descricao
                            + " - R$ "
                            + String.format(
                                    java.util.Locale.ROOT,
                                    "%.2f",
                                    preco
                            )
                    );
                } catch (EOFException fim) {
                    System.out.println(
                            "[RESULTADO] EOFException: fim dos registros."
                    );
                    break;
                }
            }
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }
    }

    private static void secao7FechamentoExterno() {
        System.out.println("\n[7 - Fechamento do stream externo]");
        File arquivo =
                Dados.arquivo("primitivos.bin");

        FileInputStream fis =
                null;

        try {
            fis = new FileInputStream(arquivo);
            DataInputStream dis =
                    new DataInputStream(fis);

            double valor =
                    dis.readDouble();

            System.out.println(
                    "[LENDO] A leitura pelo DataInputStream obteve "
                    + valor
            );

            // Este close fecha dis e tambem o FileInputStream interno.
            dis.close();
            System.out.println(
                    "[FECHANDO] dis.close() fechou o DataInputStream"
                    + " e o FileInputStream encadeado."
            );

            try {
                fis.read();
                System.out.println(
                        "[RESULTADO] O stream interno ainda parecia aberto."
                );
            } catch (IOException excecao) {
                System.out.println(
                        "[RESULTADO] O stream interno esta fechado:"
                        + " "
                        + excecao.getClass().getSimpleName()
                        + " - "
                        + excecao.getMessage()
                );
            }
        } catch (IOException excecao) {
            imprimirErro(excecao);
        } finally {
            if (fis != null) {
                try {
                    fis.close();
                } catch (IOException excecao) {
                    imprimirErro(excecao);
                }
            }
        }
    }

    private static void secao8IndependenciaDeMaquina() {
        System.out.println("\n[8 - Independencia de maquina]");

        /*
         Os metodos de DataOutputStream gravam bytes em formato big-endian
         independentemente do sistema operacional.

         Portanto, um arquivo criado no Windows pode ser lido no Linux ou
         macOS por um DataInputStream, desde que a mesma ordem de metodos
         seja usada. O formato nao depende da arquitetura interna da maquina.
        */

        System.out.println(
                "[EXPLICACAO] Data streams usam formato big-endian"
                + " independente da plataforma."
        );
        System.out.println(
                "[EXPLICACAO] Um arquivo escrito no Windows pode ser lido"
                + " no Linux mantendo-se a mesma ordem read/write."
        );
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
- - DataOutputStream grava tipos primitivos e String em formato binario.
- - O encadeamento combina FileOutputStream/DataOutputStream para escrita.
- - writeDouble=8, writeBoolean=1 e writeUTF=2+n; writeUTF inclui tamanho.
- - writeUTF (FURB) ocupa 2 bytes de tamanho mais 4 bytes de texto.
- - read() e write() devem usar exatamente o mesmo layout e a mesma ordem.
- - Para varios registros com DataInputStream, use while(true) e capture EOFException.
- - Fechar o stream externo fecha os streams internos encadeados.
- - Data streams usam formato big-endian independente de plataforma.
*/
