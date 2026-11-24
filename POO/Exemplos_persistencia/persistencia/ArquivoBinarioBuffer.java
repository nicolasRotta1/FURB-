package persistencia;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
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
 * Grava registros usando um BufferedOutputStream no meio do encadeamento.
 * A leitura usa BufferedInputStream na mesma posicao intermediaria.
 */
public class ArquivoBinarioBuffer {
    private final File arquivo;

    public ArquivoBinarioBuffer(String caminho) {
        this.arquivo = Dados.arquivo(caminho);
    }

    /**
     * Recria o arquivo e grava todos os produtos fornecidos.
     */
    void gravar(List<Produto> produtos) throws IOException {
        try (FileOutputStream fos =
                     new FileOutputStream(arquivo);
             BufferedOutputStream bos =
                     new BufferedOutputStream(fos);
             // O buffer fica no meio:
             // arquivo -> FileOutputStream -> BufferedOutputStream -> DataOutputStream
             DataOutputStream dos =
                     new DataOutputStream(bos)) {
            for (Produto produto : produtos) {
                escrever(dos, produto);
            }
        }
    }

    /**
     * Adiciona um produto sem destruir o conteudo existente.
     */
    void acrescentar(Produto produto) throws IOException {
        try (FileOutputStream fos =
                     new FileOutputStream(arquivo, true);
             BufferedOutputStream bos =
                     new BufferedOutputStream(fos);
             DataOutputStream dos =
                     new DataOutputStream(bos)) {
            escrever(dos, produto);
        }
    }

    /**
     * Le registros ate EOFException.
     */
    List<Produto> ler() throws IOException {
        List<Produto> produtos =
                new ArrayList<Produto>();

        try (FileInputStream fis =
                     new FileInputStream(arquivo);
             BufferedInputStream bis =
                     new BufferedInputStream(fis);
             // O buffer fica no meio:
             // DataInputStream -> BufferedInputStream -> FileInputStream -> arquivo
             DataInputStream dis =
                     new DataInputStream(bis)) {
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
     * Os metodos write* sao chamados no objeto DataOutputStream,
     * que e o elemento externo do encadeamento.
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
        ArquivoBinarioBuffer arquivo =
                new ArquivoBinarioBuffer("buffer-demo.bin");

        try {
            List<Produto> produtos =
                    new ArrayList<Produto>();
            produtos.add(new Produto(10, "Mouse sem fio", 89.90));
            produtos.add(new Produto(20, "Teclado mecanico", 249.00));

            arquivo.gravar(produtos);
            arquivo.acrescentar(
                    new Produto(30, "Monitor 24 polegadas", 899.99)
            );

            System.out.println("[GRAVANDO] Arquivo com buffer criado e alterado.");

            List<Produto> lidos =
                    arquivo.ler();

            System.out.println("[LENDO] Conteudo com buffer:");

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
- - BufferedOutputStream fica entre FileOutputStream e DataOutputStream.
- - BufferedInputStream fica entre FileInputStream e DataInputStream.
- - write* e read* sao chamados nos objetos Data mais externos.
- - O buffer agrupa bytes e reduz acessos ao disco.
- - close() fecha os streams encadeados e faz flush da saida.
- - Buffer muda o desempenho, mas nao o formato dos dados.
*/
