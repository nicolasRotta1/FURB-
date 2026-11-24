package persistencia;

import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Compara desempenho e comportamento de arquivos binarios
 * gravados diretamente ou com buffers intermediarios.
 */
public class ComparacaoBuffer {
    private static final int QUANTIDADE =
            100000;

    public static void main(String[] args) {
        try {
            List<Produto> produtos =
                    criarProdutos();

            aquecer(produtos);
            medir(produtos);
            provarArquivosIdenticos();
            demonstrarTamanhosDeBuffer();
            demonstrarFlush();

            explicarQuandoBufferAjudaPouco();
        } catch (IOException excecao) {
            System.out.println(
                    "[ERRO] " + excecao.getClass().getSimpleName()
                    + " - " + excecao.getMessage()
            );
        }
    }

    private static List<Produto> criarProdutos() {
        List<Produto> produtos =
                new ArrayList<Produto>();

        for (int i = 1; i <= QUANTIDADE; i++) {
            produtos.add(
                    new Produto(
                            i,
                            "Produto " + i,
                            10.0 + (i % 100)
                    )
            );
        }

        return produtos;
    }

    private static void aquecer(List<Produto> produtos)
            throws IOException {
        ArquivoBinarioDireto direto =
                new ArquivoBinarioDireto("warmup-direto.bin");
        ArquivoBinarioBuffer buffer =
                new ArquivoBinarioBuffer("warmup-buffer.bin");

        direto.gravar(produtos);
        direto.ler();
        buffer.gravar(produtos);
        buffer.ler();

        Dados.arquivo("warmup-direto.bin").delete();
        Dados.arquivo("warmup-buffer.bin").delete();

        System.out.println(
                "[AQUECIMENTO] JVM executou gravacao e leitura"
                + " dos dois formatos antes das medidas."
        );
    }

    private static void medir(List<Produto> produtos)
            throws IOException {
        double somaGravacaoDireta =
                0.0;
        double somaLeituraDireta =
                0.0;
        double somaGravacaoBuffer =
                0.0;
        double somaLeituraBuffer =
                0.0;

        for (int repeticao = 1;
             repeticao <= 3;
             repeticao++) {
            ArquivoBinarioDireto direto =
                    new ArquivoBinarioDireto(
                            "benchmark-direto.bin"
                    );

            long inicio =
                    System.nanoTime();
            direto.gravar(produtos);
            somaGravacaoDireta +=
                    milissegundosDesde(inicio);

            inicio = System.nanoTime();
            direto.ler();
            somaLeituraDireta +=
                    milissegundosDesde(inicio);

            ArquivoBinarioBuffer buffer =
                    new ArquivoBinarioBuffer(
                            "benchmark-buffer.bin"
                    );

            inicio = System.nanoTime();
            buffer.gravar(produtos);
            somaGravacaoBuffer +=
                    milissegundosDesde(inicio);

            inicio = System.nanoTime();
            buffer.ler();
            somaLeituraBuffer +=
                    milissegundosDesde(inicio);
        }

        double gravacaoDireta =
                somaGravacaoDireta / 3.0;
        double leituraDireta =
                somaLeituraDireta / 3.0;
        double gravacaoBuffer =
                somaGravacaoBuffer / 3.0;
        double leituraBuffer =
                somaLeituraBuffer / 3.0;

        System.out.println("\n[TABELA DE TEMPOS - 3 MEDICOES]");
        System.out.println(
                "operacao                 direta (ms)   buffer (ms)"
        );
        System.out.println(
                String.format(
                        java.util.Locale.ROOT,
                        "gravacao                 %.2f          %.2f",
                        gravacaoDireta,
                        gravacaoBuffer
                )
        );
        System.out.println(
                String.format(
                        java.util.Locale.ROOT,
                        "leitura                  %.2f          %.2f",
                        leituraDireta,
                        leituraBuffer
                )
        );

        /*
         Sem buffer, cada write pequeno pode demandar uma operacao de baixo
         nivel separada. Com 100 mil produtos e tres tipos por produto,
         isto pode representar cerca de 300 mil chamadas de escrita.

         O BufferedOutputStream junta os cerca de 2,7 milhoes de bytes
         resultantes em blocos de aproximadamente 8 KB, ou cerca de 330
         escritas em bloco.

         Analogia: sem buffer, levar compras uma por uma da loja;
         com buffer, colocar varios itens em uma sacola por viagem.
        */

        System.out.println(
                "[MOTIVO] Sem buffer: cerca de 300 mil writes"
                + " podem virar acessos separados ao disco."
        );
        System.out.println(
                "[MOTIVO] Os cerca de 2,7 milhoes de bytes ocupam"
                + " aproximadamente 330 blocos de 8 KB."
        );
        System.out.println(
                "[ANALOGIA] Sem buffer e levar compras uma por uma;"
                + " com buffer e usar uma sacola."
        );
    }

    private static double milissegundosDesde(long inicio) {
        long nanos =
                System.nanoTime() - inicio;
        return nanos / 1000000.0;
    }

    private static void provarArquivosIdenticos()
            throws IOException {
        Path direto =
                Dados.arquivo("benchmark-direto.bin").toPath();
        Path buffer =
                Dados.arquivo("benchmark-buffer.bin").toPath();

        long posicao =
                Files.mismatch(direto, buffer);

        System.out.println(
                "[COMPARACAO] Files.mismatch = "
                + posicao
        );
        System.out.println(
                "[RESULTADO] Os arquivos sao "
                + (posicao == -1
                        ? "IDENTICOS byte a byte."
                        : "diferentes.")
        );
        System.out.println(
                "[CONCLUSAO] O buffer muda o desempenho,"
                + " nao o resultado."
        );

        Path[] arquivos =
                new Path[]{direto, buffer};

        for (Path arquivo : arquivos) {
            long tamanho =
                    Files.size(arquivo);
            System.out.println(
                    "[RESULTADO] "
                    + arquivo.getFileName()
                    + " = "
                    + tamanho
                    + " bytes"
            );
        }
    }

    private static void demonstrarTamanhosDeBuffer()
            throws IOException {
        System.out.println("\n[TAMANHOS DE BUFFER]");
        File padrao =
                Dados.arquivo("buffer-padrao.bin");
        File customizado =
                Dados.arquivo("buffer-customizado.bin");

        // O construtor sem tamanho usa um buffer interno de 8192 bytes (8 KB).
        try (BufferedOutputStream bos =
                     new BufferedOutputStream(
                             new FileOutputStream(padrao))) {
            bos.write(65);
        }

        // O segundo construtor permite escolher o tamanho explicitamente.
        try (BufferedOutputStream bos =
                     new BufferedOutputStream(
                             new FileOutputStream(customizado),
                             64 * 1024)) {
            bos.write(65);
        }

        System.out.println(
                "[RESULTADO] BufferedOutputStream sem tamanho"
                + " usa o padrao de 8192 bytes (8 KB)."
        );
        System.out.println(
                "[RESULTADO] BufferedOutputStream(fos, 64 * 1024)"
                + " usa 65536 bytes (64 KB)."
        );
    }

    private static void demonstrarFlush()
            throws IOException {
        System.out.println("\n[FLUSH]");
        File arquivo =
                Dados.arquivo("flush-demo.bin");

        try (BufferedOutputStream bos =
                     new BufferedOutputStream(
                             new FileOutputStream(arquivo))) {
            try (DataOutputStream dos =
                         new DataOutputStream(bos)) {
                dos.writeInt(10);
                dos.writeUTF("Mouse");
                dos.writeDouble(89.90);

                System.out.println(
                        "[ANTES] length() = "
                        + arquivo.length()
                        + " bytes (dados ainda no buffer)"
                );

                dos.flush();

                System.out.println(
                        "[DEPOIS] length() = "
                        + arquivo.length()
                        + " bytes (flush enviou ao disco)"
                );
            }

            System.out.println(
                    "[FECHANDO] close() tambem faz flush automaticamente."
            );
        }

        /*
         Se o programa terminar sem close() ou flush(), os dados que ainda
         estejam apenas no BufferedOutputStream podem nunca chegar ao disco.
        */
        System.out.println(
                "[PERIGO] Sem close()/flush(), dados pequenos podem ficar"
                + " somente na memoria e ser perdidos."
        );
    }

    private static void explicarQuandoBufferAjudaPouco() {
        /*
         O buffer ajuda pouco ou quase nada quando:
         - um grande byte[] ja e escrito de uma vez;
         - a classe ja possui buffer interno, como PrintWriter(File)
           ou a leitura de Scanner ja usa buffering;

         Nessas situacoes, adicionar outro BufferedOutputStream pode
         representar trabalho duplicado sem ganho claro de desempenho.
        */

        System.out.println("\n[QUANDO O BUFFER AJUDA POUCO]");
        System.out.println(
                "[EXPLICACAO] Um grande write(byte[]) ja reduz bastante"
                + " o numero de chamadas."
        );
        System.out.println(
                "[EXPLICACAO] PrintWriter(File) e Scanner podem ja usar"
                + " buffering interno em suas operacoes."
        );
        System.out.println(
                "[EXPLICACAO] Buffer extra pode ter pouco ganho nesses casos."
        );
    }
}

/*
RESUMO PARA A PROVA
- - BufferedOutputStream junta writes em blocos e reduz acessos ao disco.
- - O buffer fica entre o stream de arquivo e o DataOutputStream.
- - Use DataOutputStream.write* e DataInputStream.read* no elemento externo.
- - Warm-up evita medicao inicial da JVM; 3 repeticoes permitem media simples.
- - Files.mismatch -1 prova que os arquivos sao byte a byte iguais.
- - flush() envia o buffer; close() tambem faz o flush.
- - O padrao do buffer usado pelo JDK e 8192 bytes (8 KB).
*/
