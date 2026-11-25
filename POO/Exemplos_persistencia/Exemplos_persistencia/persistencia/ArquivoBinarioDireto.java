package persistencia;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Grava registros sem stream intermediario de buffer.
 * O DataOutputStream chama diretamente o FileOutputStream.
 */
public class ArquivoBinarioDireto {
    private final File arquivo;

    public ArquivoBinarioDireto(String caminho) {
        this.arquivo = Dados.arquivo(caminho);
    }

    /**
     * Recria o arquivo e grava todos os produtos fornecidos.
     * A ordem dos tipos deve ser repetida exatamente na leitura.
     */
    void gravar(List<Produto> produtos) throws IOException {
        try (FileOutputStream fos =
                     new FileOutputStream(arquivo);
             DataOutputStream dos =
                     new DataOutputStream(fos)) {
            for (Produto produto : produtos) {
                escrever(dos, produto);
            }
        }
    }

    /**
     * Adiciona um produto sem apagar os registros anteriores.
     */
    void acrescentar(Produto produto) throws IOException {
        try (FileOutputStream fos =
                     new FileOutputStream(arquivo, true);
             DataOutputStream dos =
                     new DataOutputStream(fos)) {
            escrever(dos, produto);
        }
    }

    /**
     * Le registros ate EOFException, pois DataInputStream nao oferece hasNext().
     */
    List<Produto> ler() throws IOException {
        List<Produto> produtos =
                new ArrayList<Produto>();

        try (FileInputStream fis =
                     new FileInputStream(arquivo);
             DataInputStream dis =
                     new DataInputStream(fis)) {
            while (true) {
                try {
                    produtos.add(lerProduto(dis));
                } catch (EOFException fim) {
                    break;
                }
            }
        }

        return produtos;
    }

    /**
     * Grava codigo, descricao e preco nesta ordem.
     * Essa mesma ORDEM define a forma como lerProduto() deve ler.
     */
    private void escrever(
            DataOutputStream dos,
            Produto produto
    ) throws IOException {
        dos.writeInt(produto.getCodigo());
        dos.writeUTF(produto.getDescricao());
        dos.writeDouble(produto.getPreco());
    }

    private Produto lerProduto(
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

    public static void main(String[] args) {
        ArquivoBinarioDireto arquivo =
                new ArquivoBinarioDireto("direto-demo.bin");

        try {
            List<Produto> produtos =
                    new ArrayList<Produto>();
            produtos.add(new Produto(10, "Mouse sem fio", 89.90));
            produtos.add(new Produto(20, "Teclado mecanico", 249.00));

            arquivo.gravar(produtos);
            arquivo.acrescentar(
                    new Produto(30, "Monitor 24 polegadas", 899.99)
            );

            System.out.println("[GRAVANDO] Arquivo direto criado e alterado.");

            List<Produto> lidos =
                    arquivo.ler();

            System.out.println("[LENDO] Conteudo direto:");

            for (Produto produto : lidos) {
                System.out.println("[RESULTADO] " + produto);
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
- - FileOutputStream grava direto no arquivo; DataOutputStream grava tipos sobre ele.
- - No encadeamento direto nao existe BufferedOutputStream no meio.
- - gravar() recria o arquivo; acrescentar() usa append.
- - ler() repete int, UTF e double e intercepta EOFException.
- - A ordem de gravacao define obrigatoriamente a ordem de leitura.
- - Fechar o DataOutputStream tambem fecha o FileOutputStream encadeado.
*/
