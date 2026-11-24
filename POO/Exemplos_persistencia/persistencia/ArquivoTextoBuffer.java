package persistencia;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Persiste produtos em texto usando buffers intermediarios.
 */
public class ArquivoTextoBuffer {
    private final File arquivo;

    public ArquivoTextoBuffer(String caminho) {
        this.arquivo = Dados.arquivo(caminho);
    }

    /**
     * Recria o arquivo.
     * Encadeamento: FileOutputStream -> BufferedOutputStream -> PrintWriter.
     */
    void gravar(List<Produto> produtos) throws IOException {
        try (FileOutputStream fos =
                     new FileOutputStream(arquivo);
             BufferedOutputStream bos =
                     new BufferedOutputStream(fos);
             PrintWriter pw =
                     new PrintWriter(bos)) {
            for (Produto produto : produtos) {
                gravarProduto(pw, produto);
            }

            if (pw.checkError()) {
                throw new IOException("Falha ao gravar o arquivo texto.");
            }
        }
    }

    /**
     * Acrescenta dados no mesmo arquivo.
     * Encadeamento: FileOutputStream append -> BufferedOutputStream -> PrintWriter.
     */
    void acrescentar(Produto produto) throws IOException {
        try (FileOutputStream fos =
                     new FileOutputStream(arquivo, true);
             BufferedOutputStream bos =
                     new BufferedOutputStream(fos);
             PrintWriter pw =
                     new PrintWriter(bos)) {
            gravarProduto(pw, produto);

            if (pw.checkError()) {
                throw new IOException("Falha ao acrescentar no arquivo texto.");
            }
        }
    }

    /**
     * Le as linhas.
     * Encadeamento: arquivo -> FileInputStream -> BufferedInputStream -> Scanner.
     */
    List<Produto> ler() throws IOException {
        List<Produto> produtos =
                new ArrayList<Produto>();

        try (FileInputStream fis =
                     new FileInputStream(arquivo);
             BufferedInputStream bis =
                     new BufferedInputStream(fis);
             Scanner sc =
                     new Scanner(bis, "UTF-8")) {

            while (sc.hasNextLine()) {
                String linha =
                        sc.nextLine();

                if (linha.trim().isEmpty()) {
                    continue;
                }

                String[] campos =
                        linha.split(";");

                if (campos.length != 3) {
                    throw new IOException(
                            "Linha fora do formato codigo;descricao;preco: "
                            + linha
                    );
                }

                try {
                    int codigo =
                            Integer.parseInt(campos[0].trim());
                    String descricao =
                            campos[1];
                    double preco =
                            Double.parseDouble(campos[2].trim());

                    produtos.add(
                            new Produto(codigo, descricao, preco)
                    );
                } catch (NumberFormatException excecao) {
                    throw new IOException(
                            "Campo numerico invalido na linha: " + linha,
                            excecao
                    );
                }
            }

            IOException erroLeitura =
                    sc.ioException();
            if (erroLeitura != null) {
                throw erroLeitura;
            }
        }

        return produtos;
    }

    private void gravarProduto(
            PrintWriter pw,
            Produto produto
    ) {
        pw.println(
                produto.getCodigo()
                + ";"
                + produto.getDescricao()
                + ";"
                + produto.getPreco()
        );
    }

    public static void main(String[] args) {
        ArquivoTextoBuffer arquivo =
                new ArquivoTextoBuffer("texto-buffer.txt");

        try {
            List<Produto> produtos =
                    new ArrayList<Produto>();
            produtos.add(new Produto(10, "Mouse sem fio", 89.90));
            produtos.add(new Produto(20, "Teclado mecanico", 249.00));

            arquivo.gravar(produtos);
            arquivo.acrescentar(
                    new Produto(30, "Monitor 24 polegadas", 899.99)
            );

            System.out.println(
                    "[GRAVANDO] Arquivo texto com buffer criado e alterado."
            );

            List<Produto> lidos =
                    arquivo.ler();

            System.out.println("[LENDO] Conteudo com buffer:");

            for (Produto produto : lidos) {
                System.out.println(
                        "[RESULTADO] " + produto
                );
            }
        } catch (IOException excecao) {
            System.out.println(
                    "[ERRO] " + excecao.getClass().getSimpleName()
                    + " - " + excecao.getMessage()
            );
        }
    }
}

/*
RESUMO PARA A PROVA
- - O buffer fica entre FileStream e PrintWriter/Scanner.
- - PrintWriter usa println(), printf() e print().
- - Para append, FileOutputStream(true) deve ficar dentro da cadeia.
- - split(";") separa campos da linha e parseDouble() converte o preco.
- - O preco concatenado usa ponto e e convertido por Double.parseDouble().
- - UTF-8 deve ser informado para escrita e leitura.
*/
