package persistencia;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.BufferedOutputStream;
import java.io.BufferedWriter;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.RandomAccessFile;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Oito exercicios resolvidos sobre persistencia e entrada/saida em Java.
 */
public class ExerciciosProva {

    public static void main(String[] args) {
        exercicio1GravarELerLista();
        exercicio2AcrescentarProduto();
        exercicio3AlterarPrecoPorCodigo();
        exercicio4ContarTexto();
        exercicio5CopiarArquivoBinario();
        exercicio6ListarRecursivamente();
        exercicio7SerializarListaComTransient();
        exercicio8ConverterCharset();
    }

    /**
     * Enunciado: grave uma lista de produtos em binário com buffer e leia-a
     * novamente, respeitando a ordem dos campos.
     * Saída esperada: três produtos lidos do arquivo.
     */
    public static void exercicio1GravarELerLista() {
        System.out.println("\n[EXERCICIO 1 - Gravar e ler lista]");
        File arquivo =
                Dados.arquivo("prova-produtos.dat");
        List<Produto> produtos =
                produtosIniciais();

        try (DataOutputStream dos =
                     new DataOutputStream(
                             new BufferedOutputStream(
                                     new FileOutputStream(arquivo)
                             )
                     )) {
            for (Produto produto : produtos) {
                gravarProduto(dos, produto);
            }
        } catch (IOException excecao) {
            imprimirErro(1, excecao);
            return;
        }

        try (DataInputStream dis =
                     new DataInputStream(
                             new BufferedInputStream(
                                     new FileInputStream(arquivo)
                             )
                     )) {
            while (true) {
                try {
                    Produto produto =
                            lerProduto(dis);
                    System.out.println("[RESULTADO] " + produto);
                } catch (EOFException fim) {
                    break;
                }
            }

            System.out.println("[EX 1 - OK]");
        } catch (IOException excecao) {
            imprimirErro(1, excecao);
        }
    }

    /**
     * Enunciado: acrescente um produto ao arquivo binário existente sem
     * apagar seus registros anteriores.
     * Saída esperada: quatro produtos após a leitura completa.
     */
    public static void exercicio2AcrescentarProduto() {
        System.out.println("\n[EXERCICIO 2 - Acrescentar]");
        File arquivo =
                Dados.arquivo("prova-produtos.dat");

        try (DataOutputStream dos =
                     new DataOutputStream(
                             new BufferedOutputStream(
                                     new FileOutputStream(arquivo, true)
                             )
                     )) {
            gravarProduto(
                    dos,
                    new Produto(40, "Webcam HD", 179.90)
            );
        } catch (IOException excecao) {
            imprimirErro(2, excecao);
            return;
        }

        try (DataInputStream dis =
                     new DataInputStream(
                             new BufferedInputStream(
                                     new FileInputStream(arquivo)
                             )
                     )) {
            int quantidade =
                    0;

            while (true) {
                try {
                    Produto produto =
                            lerProduto(dis);
                    quantidade++;
                    System.out.println("[RESULTADO] " + produto);
                } catch (EOFException fim) {
                    break;
                }
            }

            System.out.println(
                    "[EX 2 - OK] Total de produtos = "
                    + quantidade
            );
        } catch (IOException excecao) {
            imprimirErro(2, excecao);
        }
    }

    /**
     * Enunciado: localize sequencialmente um codigo em registros fixos
     * (int codigo + double preco) e altere somente seu preco.
     * Saída esperada: o produto de codigo 3 passa a custar R$ 999.90.
     */
    public static void exercicio3AlterarPrecoPorCodigo() {
        System.out.println("\n[EXERCICIO 3 - Alterar preco por codigo]");
        File arquivo =
                Dados.arquivo("prova-registros-fixos.dat");
        int codigoProcurado =
                3;
        boolean encontrado =
                false;

        try (RandomAccessFile raf =
                     new RandomAccessFile(arquivo, "rw")) {
            raf.setLength(0);

            for (int codigo = 1; codigo <= 5; codigo++) {
                raf.writeInt(codigo);
                raf.writeDouble(100.0 * codigo);
            }

            raf.seek(0);

            while (raf.getFilePointer() < raf.length()) {
                long inicioRegistro =
                        raf.getFilePointer();
                int codigo =
                        raf.readInt();
                double preco =
                        raf.readDouble();

                System.out.println(
                        "[LENDO] codigo=" + codigo
                        + " preco=" + preco
                );

                if (codigo == codigoProcurado) {
                    raf.seek(inicioRegistro + 4);
                    raf.writeDouble(999.90);
                    encontrado = true;
                    break;
                }
            }

            if (!encontrado) {
                System.out.println(
                        "[RESULTADO] Codigo "
                        + codigoProcurado
                        + " nao encontrado."
                );
                return;
            }

            raf.seek(0);

            while (raf.getFilePointer() < raf.length()) {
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
            }

            System.out.println("[EX 3 - OK]");
        } catch (IOException excecao) {
            imprimirErro(3, excecao);
        }
    }

    /**
     * Enunciado: conte linhas, palavras e bytes de um arquivo texto.
     * Saída esperada: duas linhas, quatro palavras e 19 bytes.
     */
    public static void exercicio4ContarTexto() {
        System.out.println("\n[EXERCICIO 4 - Contar texto]");
        File arquivo =
                Dados.arquivo("prova-contagem.txt");

        try {
            Files.write(
                    arquivo.toPath(),
                    "Ola mundo\nJava I/O\n".getBytes(StandardCharsets.UTF_8)
            );
        } catch (IOException excecao) {
            imprimirErro(4, excecao);
            return;
        }

        int linhas =
                0;
        int palavras =
                0;

        try (Scanner sc =
                     new Scanner(arquivo, "UTF-8")) {
            while (sc.hasNextLine()) {
                String linha =
                        sc.nextLine();
                linhas++;

                String texto =
                        linha.trim();

                if (!texto.isEmpty()) {
                    palavras += texto.split("\\s+").length;
                }
            }

            System.out.println(
                    "[RESULTADO] linhas="
                    + linhas
                    + ", palavras="
                    + palavras
                    + ", bytes="
                    + arquivo.length()
            );
            System.out.println("[EX 4 - OK]");
        } catch (IOException excecao) {
            imprimirErro(4, excecao);
        }
    }

    /**
     * Enunciado: copie um arquivo binário byte a byte e com buffer,
     * compare tempos e confirme que os resultados são iguais.
     * Saída esperada: tempos em ms e Files.mismatch igual a -1.
     */
    public static void exercicio5CopiarArquivoBinario() {
        System.out.println("\n[EXERCICIO 5 - Copiar arquivo binario]");
        File origem =
                Dados.arquivo("prova-origem.bin");
        File copiaByte =
                Dados.arquivo("prova-copia-byte.bin");
        File copiaBuffer =
                Dados.arquivo("prova-copia-buffer.bin");

        byte[] conteudo =
                new byte[64 * 1024];

        for (int i = 0; i < conteudo.length; i++) {
            conteudo[i] = (byte) (i % 256);
        }

        try {
            Files.write(origem.toPath(), conteudo);
        } catch (IOException excecao) {
            imprimirErro(5, excecao);
            return;
        }

        long inicio =
                System.nanoTime();

        try (FileInputStream fis =
                     new FileInputStream(origem);
             FileOutputStream fos =
                     new FileOutputStream(copiaByte)) {
            int dado;

            while ((dado = fis.read()) != -1) {
                fos.write(dado);
            }
        } catch (IOException excecao) {
            imprimirErro(5, excecao);
            return;
        }

        double tempoByte =
                (System.nanoTime() - inicio) / 1000000.0;
        inicio =
                System.nanoTime();

        try (FileInputStream fis =
                     new FileInputStream(origem);
             FileOutputStream fos =
                     new FileOutputStream(copiaBuffer)) {
            byte[] buffer =
                    new byte[8192];
            int quantidade;

            while ((quantidade = fis.read(buffer)) != -1) {
                fos.write(buffer, 0, quantidade);
            }
        } catch (IOException excecao) {
            imprimirErro(5, excecao);
            return;
        }

        double tempoBuffer =
                (System.nanoTime() - inicio) / 1000000.0;

        try {
            long diferenca =
                    Files.mismatch(
                            copiaByte.toPath(),
                            copiaBuffer.toPath()
                    );

            System.out.printf(
                    java.util.Locale.ROOT,
                    "[RESULTADO] byte a byte=%.2f ms; buffer=%.2f ms; mismatch=%d%n",
                    tempoByte,
                    tempoBuffer,
                    diferenca
            );
            System.out.println(
                    diferenca == -1
                            ? "[EX 5 - OK] As copias sao identicas."
                            : "[ERRO EX 5] As copias diferem."
            );
        } catch (IOException excecao) {
            imprimirErro(5, excecao);
        }
    }

    /**
     * Enunciado: liste uma pasta recursivamente, identando diretórios,
     * mostrando o tamanho dos arquivos e somando os bytes.
     * Saída esperada: arquivos em dois níveis e o total em bytes.
     */
    public static void exercicio6ListarRecursivamente() {
        System.out.println("\n[EXERCICIO 6 - Listagem recursiva]");
        File raiz =
                Dados.arquivo("prova-listagem");

        try {
            File pastaImagens =
                    new File(raiz, "imagens");
            File pastaDocumentos =
                    new File(raiz, "documentos");
            File pastaAulas =
                    new File(pastaDocumentos, "aulas");

            Files.createDirectories(pastaImagens.toPath());
            Files.createDirectories(pastaAulas.toPath());
            Files.write(
                    new File(pastaImagens, "foto.bin").toPath(),
                    new byte[]{1, 2, 3, 4}
            );
            Files.write(
                    new File(pastaDocumentos, "resumo.txt").toPath(),
                    new byte[]{65, 66, 67}
            );
            Files.write(
                    new File(pastaAulas, "io.txt").toPath(),
                    new byte[]{68, 69}
            );

            long total =
                    listarRecursivamente(raiz, 0);

            System.out.println(
                    "[RESULTADO] Tamanho total dos arquivos = "
                    + total
                    + " bytes"
            );
            System.out.println("[EX 6 - OK]");
        } catch (IOException | SecurityException excecao) {
            imprimirErro(6, excecao);
        }
    }

    private static long listarRecursivamente(
            File pasta,
            int nivel
    ) throws IOException {
        File[] itens =
                pasta.listFiles();

        if (itens == null) {
            throw new IOException(
                    "Nao foi possivel listar " + pasta
            );
        }

        long total =
                0;
        String recuo =
                repetir("  ", nivel);

        System.out.println(
                recuo + "[DIR] " + pasta.getName()
        );

        for (File item : itens) {
            if (item.isDirectory()) {
                total +=
                        listarRecursivamente(item, nivel + 1);
            } else {
                long tamanho =
                        item.length();
                total += tamanho;

                System.out.println(
                        repetir("  ", nivel + 1)
                        + "[ARQ] "
                        + item.getName()
                        + " - "
                        + tamanho
                        + " bytes"
                );
            }
        }

        return total;
    }

    private static String repetir(String texto, int vezes) {
        StringBuilder resultado =
                new StringBuilder();

        for (int i = 0; i < vezes; i++) {
            resultado.append(texto);
        }

        return resultado.toString();
    }

    /**
     * Enunciado: serialize uma lista de produtos que contém um atributo
     * transient e confirme que esse atributo volta com valor padrão.
     * Saída esperada: o produto é restaurado e observacaoTransient é null.
     */
    public static void exercicio7SerializarListaComTransient() {
        System.out.println("\n[EXERCICIO 7 - Serializacao e transient]");
        File arquivo =
                Dados.arquivo("prova-serializacao-transient.bin");
        List<Produto> produtos =
                new ArrayList<Produto>();
        produtos.add(
                new ProdutoComObservacao(
                        10,
                        "Mouse sem fio",
                        89.90,
                        "valor temporario"
                )
        );
        produtos.add(
                new ProdutoComObservacao(
                        20,
                        "Teclado mecanico",
                        249.00,
                        "outra observacao"
                )
        );

        try (ObjectOutputStream oos =
                     new ObjectOutputStream(
                             new BufferedOutputStream(
                                     new FileOutputStream(arquivo)
                             )
                     )) {
            oos.writeObject(produtos);
        } catch (IOException excecao) {
            imprimirErro(7, excecao);
            return;
        }

        try (ObjectInputStream ois =
                     new ObjectInputStream(
                             new BufferedInputStream(
                                     new FileInputStream(arquivo)
                             )
                     )) {
            // readObject retorna Object; o tipo generico da lista foi apagado
            // em tempo de execucao, entao o compilador nao consegue validar o cast.
            @SuppressWarnings("unchecked")
            List<Produto> lidos =
                    (List<Produto>) ois.readObject();

            for (Produto produto : lidos) {
                System.out.println("[RESULTADO] " + produto);

                if (produto instanceof ProdutoComObservacao) {
                    ProdutoComObservacao comObservacao =
                            (ProdutoComObservacao) produto;
                    System.out.println(
                            "[TRANSIENT] observacaoTransient = "
                            + comObservacao.getObservacaoTransient()
                    );
                }
            }

            System.out.println("[EX 7 - OK]");
        } catch (IOException | ClassNotFoundException excecao) {
            imprimirErro(7, excecao);
        }
    }

    /**
     * Enunciado: leia texto codificado em ISO-8859-1 e grave uma cópia
     * equivalente em UTF-8.
     * Saída esperada: os acentos permanecem corretos na cópia UTF-8.
     */
    public static void exercicio8ConverterCharset() {
        System.out.println("\n[EXERCICIO 8 - Converter charset]");
        File origem =
                Dados.arquivo("prova-iso-8859-1.txt");
        File destino =
                Dados.arquivo("prova-utf-8.txt");
        Charset charsetOrigem =
                StandardCharsets.ISO_8859_1;

        try {
            Files.write(
                    origem.toPath(),
                    "Acentuacao: áéíóú ç\n"
                            .getBytes(charsetOrigem)
            );
        } catch (IOException excecao) {
            imprimirErro(8, excecao);
            return;
        }

        try (BufferedReader leitor =
                     Files.newBufferedReader(
                             origem.toPath(),
                             charsetOrigem
                     );
             BufferedWriter escritor =
                     Files.newBufferedWriter(
                             destino.toPath(),
                             StandardCharsets.UTF_8
                     )) {
            String linha;

            while ((linha = leitor.readLine()) != null) {
                escritor.write(linha);
                escritor.newLine();
            }
        } catch (IOException excecao) {
            imprimirErro(8, excecao);
            return;
        }

        try {
            String texto =
                    new String(
                            Files.readAllBytes(destino.toPath()),
                            StandardCharsets.UTF_8
                    );

            System.out.println(
                    "[RESULTADO] Copia UTF-8: " + texto.trim()
            );
            System.out.println("[EX 8 - OK]");
        } catch (IOException excecao) {
            imprimirErro(8, excecao);
        }
    }

    private static List<Produto> produtosIniciais() {
        List<Produto> produtos =
                new ArrayList<Produto>();
        produtos.add(new Produto(10, "Mouse sem fio", 89.90));
        produtos.add(new Produto(20, "Teclado mecanico", 249.00));
        produtos.add(new Produto(30, "Monitor 24 polegadas", 899.99));
        return produtos;
    }

    private static void gravarProduto(
            DataOutputStream dos,
            Produto produto
    ) throws IOException {
        dos.writeInt(produto.getCodigo());
        dos.writeUTF(produto.getDescricao());
        dos.writeDouble(produto.getPreco());
    }

    private static Produto lerProduto(
            DataInputStream dis
    ) throws IOException {
        int codigo =
                dis.readInt();
        String descricao =
                dis.readUTF();
        double preco =
                dis.readDouble();
        return new Produto(codigo, descricao, preco);
    }

    private static void imprimirErro(
            int exercicio,
            Exception excecao
    ) {
        System.out.println(
                "[ERRO EX " + exercicio + "] "
                + excecao.getClass().getSimpleName()
                + " - "
                + excecao.getMessage()
        );
    }

    /**
     * Especializacao para mostrar que transient volta ao valor padrao.
     */
    public static class ProdutoComObservacao extends Produto {
        private static final long serialVersionUID = 1L;
        private transient String observacaoTransient;

        public ProdutoComObservacao() {
        }

        public ProdutoComObservacao(
                int codigo,
                String descricao,
                double preco,
                String observacaoTransient
        ) {
            super(codigo, descricao, preco);
            this.observacaoTransient = observacaoTransient;
        }

        public String getObservacaoTransient() {
            return observacaoTransient;
        }

        public void setObservacaoTransient(String observacaoTransient) {
            this.observacaoTransient = observacaoTransient;
        }
    }
}

/*
RESUMO PARA A PROVA
- - writeInt + writeUTF + writeDouble devem ser lidos na mesma ordem.
- - append binario usa FileOutputStream(arquivo, true).
- - RandomAccessFile edita registro fixo com seek(); guarde o inicio para voltar.
- - Scanner percorre linhas; File.length() informa bytes, nao caracteres.
- - Buffer copia varios bytes por leitura e escrita.
- - listFiles() permite recursao; length() soma tamanhos de arquivos.
- - transient volta ao valor padrao apos desserializacao.
- - Charset deve ser declarado ao ler e escrever texto.
*/
