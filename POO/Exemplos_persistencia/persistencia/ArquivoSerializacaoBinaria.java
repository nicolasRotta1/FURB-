package persistencia;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Persiste uma lista de produtos com serializacao de objetos Java.
 */
public class ArquivoSerializacaoBinaria {
    private final File arquivo;

    public ArquivoSerializacaoBinaria(String caminho) {
        this.arquivo = Dados.arquivo(caminho);
    }

    /**
     * Recria o arquivo e grava a lista inteira em uma chamada.
     * ArrayList e serializavel quando seus elementos tambem sao.
     */
    void gravar(List<Produto> produtos) throws IOException {
        try (FileOutputStream fos =
                     new FileOutputStream(arquivo);
             BufferedOutputStream bos =
                     new BufferedOutputStream(fos);
             ObjectOutputStream oos =
                     new ObjectOutputStream(bos)) {
            oos.writeObject(produtos);
        }
    }

    /**
     * A serializacao nao oferece append de objetos ao fim do fluxo.
     * Por isso, le a lista, altera-a em memoria e recria o arquivo completo.
     */
    void acrescentar(Produto produto) throws IOException {
        List<Produto> produtos =
                ler();
        produtos.add(produto);
        gravar(produtos);
    }

    /**
     * Le a lista que foi gravada por um unico writeObject().
     */
    @SuppressWarnings("unchecked")
    List<Produto> ler() throws IOException {
        try (FileInputStream fis =
                     new FileInputStream(arquivo);
             BufferedInputStream bis =
                     new BufferedInputStream(fis);
             ObjectInputStream ois =
                     new ObjectInputStream(bis)) {
            Object objeto =
                    ois.readObject();

            return (List<Produto>) objeto;
        } catch (ClassNotFoundException excecao) {
            throw new IOException(
                    "A classe gravada nao esta disponivel.",
                    excecao
            );
        }
    }

    public static void main(String[] args) {
        ArquivoSerializacaoBinaria arquivo =
                new ArquivoSerializacaoBinaria("produtos-serializados.bin");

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
                    "[GRAVANDO] Lista criada com dois produtos;"
                    + " terceiro produto acrescentado por leitura e regravacao."
            );
            System.out.println("[LENDO] Lista serializada:");

            for (Produto produto : arquivo.ler()) {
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
- - ObjectOutputStream grava objetos que implementam Serializable.
- - writeObject(produtos) grava a lista inteira em uma chamada.
- - ArrayList e Serializable, desde que os elementos tambem sejam.
- - Serializacao nao tem append simples: leia, altere em memoria e regrave.
- - readObject() retorna Object; a leitura deve conhecer o tipo gravado.
- - ClassNotFoundException e convertida em IOException neste exemplo.
*/
