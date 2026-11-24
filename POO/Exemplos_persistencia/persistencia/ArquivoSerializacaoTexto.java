package persistencia;

import java.beans.XMLDecoder;
import java.beans.XMLEncoder;
import java.beans.ExceptionListener;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Persiste uma lista de produtos em XML usando os beans Java.
 */
public class ArquivoSerializacaoTexto {
    private final File arquivo;

    public ArquivoSerializacaoTexto(String caminho) {
        this.arquivo = Dados.arquivo(caminho);
    }

    /**
     * Recria o XML e grava a lista completa em uma chamada.
     */
    void gravar(List<Produto> produtos) throws IOException {
        Exception[] erroCodificacao =
                new Exception[1];

        try (FileOutputStream fos =
                     new FileOutputStream(arquivo);
             BufferedOutputStream bos =
                     new BufferedOutputStream(fos);
             XMLEncoder encoder =
                     new XMLEncoder(bos)) {
            encoder.setExceptionListener(
                    excecao -> erroCodificacao[0] = excecao
            );
            encoder.writeObject(produtos);
        }

        if (erroCodificacao[0] != null) {
            throw new IOException(
                    "XMLEncoder nao conseguiu gravar a lista.",
                    erroCodificacao[0]
            );
        }
    }

    /**
     * Le a lista, adiciona o produto em memoria e recria o XML.
     * XMLEncoder nao oferece append seguro a um documento XML existente.
     */
    void acrescentar(Produto produto) throws IOException {
        List<Produto> produtos =
                ler();
        produtos.add(produto);
        gravar(produtos);
    }

    /**
     * Decodifica a lista gravada pelo XMLEncoder.
     */
    @SuppressWarnings("unchecked")
    List<Produto> ler() throws IOException {
        Exception[] erroDecodificacao =
                new Exception[1];
        Object objeto;

        try (FileInputStream fis =
                     new FileInputStream(arquivo);
             BufferedInputStream bis =
                     new BufferedInputStream(fis);
             XMLDecoder decoder =
                     new XMLDecoder(bis)) {
            decoder.setExceptionListener(
                    excecao -> erroDecodificacao[0] = excecao
            );
            // XMLDecoder devolve Object; o cast recupera o tipo da lista,
            // que nao fica disponivel ao compilador por causa do apagamento
            // de tipos genericos em tempo de execucao.
            objeto = decoder.readObject();
        }

        if (erroDecodificacao[0] != null) {
            throw new IOException(
                    "XMLDecoder nao conseguiu ler a lista.",
                    erroDecodificacao[0]
            );
        }

        if (!(objeto instanceof List<?>)) {
            throw new IOException(
                    "O XML nao contem uma lista de produtos."
            );
        }

        return (List<Produto>) objeto;
    }

    public static void main(String[] args) {
        ArquivoSerializacaoTexto arquivo =
                new ArquivoSerializacaoTexto("produtos.xml");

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
                    "[GRAVANDO] Lista XML criada com dois produtos;"
                    + " terceiro produto acrescentado por leitura e regravacao."
            );
            System.out.println("[LENDO] Lista XML:");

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
- - XMLEncoder grava beans Java como XML legivel.
- - XMLDecoder.readObject() retorna Object; a lista precisa ser convertida.
- - @SuppressWarnings("unchecked") silencia a verificacao impossivel de List<Produto>.
- - JavaBean exige construtor publico sem parametros e getters/setters publicos.
- - Acrescentar e feito lendo a lista, alterando-a e regravando o documento.
- - XMLEncoder/XMLDecoder pertencem ao JDK, sem biblioteca externa.
*/
