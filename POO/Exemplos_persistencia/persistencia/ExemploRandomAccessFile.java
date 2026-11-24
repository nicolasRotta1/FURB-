package persistencia;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * Demonstra edicao no meio de um arquivo binario por posicao.
 * RandomAccessFile permite ir diretamente a qualquer registro.
 */
public class ExemploRandomAccessFile {
    private static final int TAMANHO_REGISTRO =
            4 + 8;
    private static final int TAMANHO_TEXTO =
            30;
    private static final int TAMANHO_REGISTRO_TEXTO =
            4 + (TAMANHO_TEXTO * 2) + 8;

    public static void main(String[] args) {
        secao1Motivacao();
        secao2Modos();
        secao3CriarRegistros();
        secao4LerPorIndice();
        secao5AtualizarPreco();
        secao6PonteiroSeekSkip();
        secao7Acrescentar();
        secao8ExcluirUltimo();
        secao9TextoTamanhoFixo();
        secao10UtfVariavel();
        secao11ArquivosTexto();
    }

    private static void secao1Motivacao() {
        System.out.println("\n[1 - Por que RandomAccessFile]");

        /*
         Streams de dados:
         - DataOutputStream trabalha principalmente em ordem sequencial;
         - DataOutputStream pode recrear ou acrescentar, mas nao editar no meio;
         - FileInputStream e FileOutputStream sao unidirecionais.

         RandomAccessFile:
         - le e escreve no mesmo objeto;
         - move o ponteiro por seek(long);
         - implementa DataInput e DataOutput;
         - possui readInt, writeDouble, readUTF, readChars, writeChars etc.
        */

        System.out.println(
                "[EXPLICACAO] Streams sao sequenciais;"
                + " gravar no meio exige RandomAccessFile."
        );
        System.out.println(
                "[EXPLICACAO] RandomAccessFile abre leitura e escrita no mesmo objeto"
                + " e oferece seek(long)."
        );
    }

    private static void secao2Modos() {
        System.out.println("\n[2 - Modos de abertura]");

        /*
         MODO  Operacao
         r     somente leitura
         rw    leitura e escrita
         rws   leitura/escrita + sincronizacao dos dados e metadados
         rwd   leitura/escrita + sincronizacao dos dados
        */

        System.out.println("[TABELA] r  = somente leitura");
        System.out.println("[TABELA] rw = leitura e escrita");
        System.out.println(
                "[TABELA] rws = leitura/escrita com sincronizacao de dados e metadados"
        );
        System.out.println(
                "[TABELA] rwd = leitura/escrita com sincronizacao dos dados"
        );
        System.out.println(
                "[EXPLICACAO] rws/rwd sao mais lentos;"
                + " sincronizam mais dados com o armazenamento."
        );

        File arquivo =
                Dados.arquivo("produtos.dat");

        try (RandomAccessFile raf =
                     new RandomAccessFile(arquivo, "rw")) {
            raf.setLength(12);
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        try (RandomAccessFile raf =
                     new RandomAccessFile(arquivo, "r")) {
            try {
                raf.writeDouble(123.45);
            } catch (IOException excecao) {
                System.out.println(
                        "[EXCECAO r] " + excecao.getClass().getName()
                        + " - " + excecao.getMessage()
                );
            }
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        try (RandomAccessFile raf =
                     new RandomAccessFile(arquivo, "rw")) {
            System.out.println(
                    "[MODO rw] Arquivo aberto para leitura e escrita;"
                    + " ponteiro inicial = " + raf.getFilePointer()
            );
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }
    }

    private static void secao3CriarRegistros() {
        System.out.println("\n[3 - Criar cinco registros]");
        File arquivo =
                Dados.arquivo("produtos.dat");
        double[] precos =
                new double[]{89.90, 249.00, 599.90, 899.99, 1299.00};

        try (RandomAccessFile raf =
                     new RandomAccessFile(arquivo, "rw")) {
            raf.setLength(0);

            for (int i = 1; i <= 5; i++) {
                raf.writeInt(i);
                raf.writeDouble(precos[i - 1]);
            }

            System.out.println(
                    "[GRAVANDO] Ponteiro final = "
                    + raf.getFilePointer()
            );
            System.out.println(
                    "[RESULTADO] length() = "
                    + raf.length()
                    + " bytes"
            );
            System.out.println(
                    "[CALCULO] 5 registros * "
                    + TAMANHO_REGISTRO
                    + " bytes = "
                    + (5 * TAMANHO_REGISTRO)
                    + " bytes"
            );
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }
    }

    private static void secao4LerPorIndice() {
        System.out.println("\n[4 - Ler registros por indice]");
        File arquivo =
                Dados.arquivo("produtos.dat");

        try (RandomAccessFile raf =
                     new RandomAccessFile(arquivo, "r")) {
            lerRegistroPorIndice(raf, 0);
            lerRegistroPorIndice(raf, 2);
            lerRegistroPorIndice(raf, 4);

            System.out.println(
                    "[EXPLICACAO] seek() pulou diretamente;"
                    + " os registros entre 0 e 2 e entre 2 e 4 nao foram lidos."
            );
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }
    }

    private static void lerRegistroPorIndice(
            RandomAccessFile raf,
            int indice
    ) throws IOException {
        raf.seek(indice * TAMANHO_REGISTRO);

        System.out.println(
                "[SEEK] indice " + indice
                + " => posicao "
                + (indice * TAMANHO_REGISTRO)
        );

        int codigo =
                raf.readInt();
        double preco =
                raf.readDouble();

        System.out.println(
                "[RESULTADO] codigo=" + codigo
                + " preco="
                + String.format(
                        java.util.Locale.ROOT,
                        "%.2f",
                        preco
                )
        );
        System.out.println(
                "[PONTEIRO] apos ler o registro = "
                + raf.getFilePointer()
        );
    }

    private static void secao5AtualizarPreco() {
        System.out.println("\n[5 - Atualizar somente o preco]");
        File arquivo =
                Dados.arquivo("produtos.dat");

        byte[] antes =
                null;

        try {
            antes = Files.readAllBytes(arquivo.toPath());
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        System.out.println("[HEX ANTES]");
        Dados.imprimirHex(arquivo);

        try (RandomAccessFile raf =
                     new RandomAccessFile(arquivo, "rw")) {
            int indice =
                    2;
            long posicao =
                    indice * TAMANHO_REGISTRO + 4;

            /*
             Byte 0 / 4 / 12 / 16 / 24 / 28 / 36

             registro 0: codigo 0-3 | preco 4-11
             registro 1: codigo 12-15 | preco 16-23
             registro 2: codigo 24-27 | preco 28-35

             seek(2*12+4) = seek(28): edita apenas os 8 bytes do preco.
            */

            raf.seek(posicao);
            System.out.println(
                    "[SEEK] seek(2*12+4) = "
                    + posicao
            );
            raf.writeDouble(999.90);

            System.out.println(
                    "[PONTEIRO] apos writeDouble = "
                    + raf.getFilePointer()
            );
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        System.out.println("[HEX DEPOIS]");
        Dados.imprimirHex(arquivo);

        try {
            byte[] depois =
                    Files.readAllBytes(arquivo.toPath());
            int bytesAlterados =
                    0;

            if (antes != null
                    && antes.length == depois.length) {
                for (int i = 0;
                     i < antes.length;
                     i++) {
                    if (antes[i] != depois[i]) {
                        bytesAlterados++;
                    }
                }
            }

            System.out.println(
                    "[RESULTADO] writeDouble substituiu 8 bytes;"
                    + " bytes com valor diferente = "
                    + bytesAlterados
            );
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        lerTodosOsRegistros();
    }

    private static void lerTodosOsRegistros() {
        File arquivo =
                Dados.arquivo("produtos.dat");

        try (RandomAccessFile raf =
                     new RandomAccessFile(arquivo, "r")) {
            System.out.println("[RESULTADO] Todos os registros:");

            while (raf.getFilePointer()
                    < raf.length()) {
                int codigo =
                        raf.readInt();
                double preco =
                        raf.readDouble();

                System.out.println(
                        "[REGISTRO] "
                        + codigo
                        + " - R$ "
                        + String.format(
                                java.util.Locale.ROOT,
                                "%.2f",
                                preco
                        )
                );
                System.out.println(
                        "[PONTEIRO] "
                        + raf.getFilePointer()
                );
            }
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }
    }

    private static void secao6PonteiroSeekSkip() {
        System.out.println("\n[6 - Ponteiro, seek e skipBytes]");
        File arquivo =
                Dados.arquivo("produtos.dat");

        try (RandomAccessFile raf =
                     new RandomAccessFile(arquivo, "r")) {
            System.out.println(
                    "[PONTEIRO] inicio = "
                    + raf.getFilePointer()
            );

            raf.seek(50);
            System.out.println(
                    "[SEEK] seek(50) posiciona no 51o byte;"
                    + " ponteiro = "
                    + raf.getFilePointer()
            );

            int pulados =
                    raf.skipBytes(4);
            System.out.println(
                    "[SKIP] skipBytes(4) pulou "
                    + pulados
                    + " bytes; ponteiro = "
                    + raf.getFilePointer()
            );
            System.out.println(
                    "[EXPLICACAO] seek(long) e absoluto;"
                    + " skipBytes(int) e relativo."
            );
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }
    }

    private static void secao7Acrescentar() {
        System.out.println("\n[7 - Acrescentar registro]");
        File arquivo =
                Dados.arquivo("produtos.dat");

        try (RandomAccessFile raf =
                     new RandomAccessFile(arquivo, "rw")) {
            raf.seek(raf.length());

            long inicio =
                    raf.getFilePointer();

            raf.writeInt(6);
            raf.writeDouble(1799.00);

            System.out.println(
                    "[APPEND] inicio em "
                    + inicio
                    + "; ponteiro final = "
                    + raf.getFilePointer()
            );
            System.out.println(
                    "[RESULTADO] length() = "
                    + raf.length()
                    + " bytes"
            );
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }
    }

    private static void secao8ExcluirUltimo() {
        System.out.println("\n[8 - Excluir ultimo registro]");
        File arquivo =
                Dados.arquivo("produtos.dat");

        try (RandomAccessFile raf =
                     new RandomAccessFile(arquivo, "rw")) {
            long novoTamanho =
                    raf.length() - TAMANHO_REGISTRO;

            // setLength recebe o novo tamanho menor que o tamanho atual para truncar.
            System.out.println(
                    "[TRUNCAR] comprimento atual = "
                    + raf.length()
                    + "; novo comprimento = "
                    + novoTamanho
            );

            raf.setLength(novoTamanho);

            System.out.println(
                    "[RESULTADO] length() apos truncar = "
                    + raf.length()
                    + " bytes"
            );
            System.out.println(
                    "[EXPLICACAO] setLength() removeu os 12 bytes"
                    + " do ultimo registro."
            );
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }
    }

    private static void secao9TextoTamanhoFixo() {
        System.out.println("\n[9 - Texto com tamanho fixo]");
        File arquivo =
                Dados.arquivo("produtos-texto-fixo.dat");

        try (RandomAccessFile raf =
                     new RandomAccessFile(arquivo, "rw")) {
            raf.setLength(0);

            gravarTextoFixo(
                    raf,
                    10,
                    "Mouse sem fio",
                    89.90
            );
            gravarTextoFixo(
                    raf,
                    20,
                    "Teclado mecanico",
                    249.00
            );
            gravarTextoFixo(
                    raf,
                    30,
                    "Uma descricao muito mais longa que trinta caracteres",
                    899.99
            );

            System.out.println(
                    "[RESULTADO] length() = "
                    + raf.length()
                    + " bytes"
            );
            System.out.println(
                    "[CALCULO] "
                    + TAMANHO_TEXTO
                    + " chars * 2 bytes + 4 bytes codigo"
                    + " + 8 bytes preco = "
                    + TAMANHO_REGISTRO_TEXTO
                    + " bytes por registro"
            );
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        try (RandomAccessFile raf =
                     new RandomAccessFile(arquivo, "r")) {
            while (raf.getFilePointer()
                    < raf.length()) {
                int codigo =
                        raf.readInt();
                char[] chars =
                        new char[TAMANHO_TEXTO];

                for (int i = 0; i < TAMANHO_TEXTO; i++) {
                    chars[i] = raf.readChar();
                }

                double preco =
                        raf.readDouble();
                String descricao =
                        new String(chars).trim();

                System.out.println(
                        "[REGISTRO TEXTO] "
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
            }
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }
    }

    private static void gravarTextoFixo(
            RandomAccessFile raf,
            int codigo,
            String descricao,
            double preco
    ) throws IOException {
        char[] chars =
                new char[TAMANHO_TEXTO];
        Arrays.fill(chars, ' ');

        // writeChars usa exatamente 2 bytes por char em cada registro.
        // Truncar pela quantidade de chars impede exceder 30 posicoes.
        String texto =
                descricao;

        if (texto.length() > TAMANHO_TEXTO) {
            texto =
                    texto.substring(0, TAMANHO_TEXTO);
        }

        char[] textoChars =
                texto.toCharArray();

        for (int i = 0; i < textoChars.length; i++) {
            chars[i] = textoChars[i];
        }

        raf.writeInt(codigo);

        for (char caracter : chars) {
            raf.writeChar(caracter);
        }

        raf.writeDouble(preco);
    }

    private static void secao10UtfVariavel() {
        System.out.println("\n[10 - ERRADO vs CERTO]");

        /*
         ERRADO: writeUTF grava 2 bytes de tamanho seguidos por n bytes
         codificados em UTF. O tamanho muda conforme o texto.

         CERTO: usar exatamente 30 chars em UTF-16 com writeChars,
         como feito no produto-texto-fixo.dat.
        */

        System.out.println(
                "[ERRADO] writeUTF() usa tamanho variavel:"
                + " 2 bytes + n bytes."
        );
        System.out.println(
                "[CERTO] writeChars() em char[30] usa"
                + " sempre 30 * 2 = 60 bytes."
        );
        System.out.println(
                "[EXPLICACAO] Com tamanho variavel, o indice nao gera"
                + " automaticamente a posicao correta."
        );
        System.out.println(
                "[EXPLICACAO] Um registro em String fica com enderecos"
                + " diferentes, impedindo seek(indice * tamanho)."
        );

        byte[] utf =
                "FURB".getBytes(StandardCharsets.UTF_8);

        System.out.println(
                "[EXEMPLO] writeUTF(\"FURB\") ocupa"
                + " 2 bytes de tamanho + "
                + utf.length
                + " bytes = 6 bytes."
        );
    }

    private static void secao11ArquivosTexto() {
        System.out.println("\n[11 - Arquivos de texto]");

        /*
         Arquivos de texto nao oferecem acesso direto por indice:
         cada linha pode ter tamanho diferente.

         Para alterar uma linha:
         1. ler todas as linhas;
         2. modificar a linha desejada na memoria;
         3. recriar o arquivo no modo de gravacao;
         4. escrever novamente todas as linhas atualizadas.
        */

        System.out.println(
                "[EXPLICACAO] Linhas de texto tem comprimentos diferentes;"
                + " nao existe seek(indice * tamanhoLinha)."
        );
        System.out.println(
                "[PROCESSO] ler tudo -> alterar em memoria"
                + " -> recriar o arquivo -> escrever tudo novamente"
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
- - RandomAccessFile permite leitura e escrita no mesmo objeto por seek().
- - getFilePointer() informa a posicao atual; seek() e absoluta e skipBytes() e relativa.
- - seek(50) posiciona no 51o byte porque o indice comeca em zero.
- - Registro fixo int+double ocupa 12 bytes.
- - seek(indice*12+4) posiciona no preco; setLength() exclui bytes a partir do final.
- - Texto fixo usa chars ou bytes com largura fixa; writeUTF pode variar.
- - Arquivos texto precisam ser lidos, modificados e recriados em arquivos sequenciais.
*/
