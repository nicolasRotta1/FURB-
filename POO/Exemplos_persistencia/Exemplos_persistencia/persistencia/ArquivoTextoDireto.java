package persistencia;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Persiste produtos em texto usando PrintWriter/File diretamente.
 */
public class ArquivoTextoDireto {
    private final File arquivo;

    public ArquivoTextoDireto(String caminho) {
        this.arquivo = Dados.arquivo(caminho);
    }

    /**
     * Recria o arquivo e grava um produto por linha.
     * A ordem escrita e codigo;descricao;preco.
     */
    void gravar(List<Produto> produtos) throws IOException {
        // PrintWriter(File) recria o arquivo quando abrange o caminho.
        try (PrintWriter pw = new PrintWriter(arquivo)) {
            for (Produto produto : produtos) {
                gravarProduto(pw, produto);
            }

            if (pw.checkError()) {
                throw new IOException("Falha ao gravar o arquivo texto.");
            }
        }
    }

    /**
     * Acrescenta uma linha; PrintWriter(File) recria, por isso use
     * PrintWriter(new FileOutputStream(arquivo, true)).
     */
    void acrescentar(Produto produto) throws IOException {
        try (PrintWriter pw =
                     new PrintWriter(
                             new FileOutputStream(arquivo, true)
                     )) {
            gravarProduto(pw, produto);

            if (pw.checkError()) {
                throw new IOException("Falha ao acrescentar no arquivo texto.");
            }
        }
    }

    /**
     * Le todas as linhas e transforma cada campo em Produto.
     */
    List<Produto> ler() throws IOException {
        List<Produto> produtos =
                new ArrayList<Produto>();

        try (Scanner sc =
                     new Scanner(arquivo)) {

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
        // Double.toString usa ponto decimal; o arquivo nao depende do Locale.
        pw.println(
                produto.getCodigo()
                + ";"
                + produto.getDescricao()
                + ";"
                + produto.getPreco()
        );
    }

    public static void main(String[] args) {
        ArquivoTextoDireto arquivo =
                new ArquivoTextoDireto("texto-direto.txt");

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
                    "[GRAVANDO] Arquivo texto direto criado e alterado."
            );

            List<Produto> lidos =
                    arquivo.ler();

            System.out.println("[LENDO] Conteudo direto:");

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
- - PrintWriter(File) recria o arquivo; para append use FileOutputStream(..., true).
- - nextLine() divide cada linha; split(";") separa codigo, descricao e preco.
- - Double.parseDouble() exige ponto, nao virgula.
- - O preco concatenado usa ponto e e convertido por Double.parseDouble().
- - Scanner(File) oferece metodos por linha e por token.
- - Arquivos texto sao legiveis, mas nao permitem seek por tamanho fixo.
*/
