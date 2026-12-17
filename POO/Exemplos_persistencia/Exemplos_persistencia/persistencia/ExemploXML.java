package persistencia;

import java.beans.ExceptionListener;
import java.beans.XMLDecoder;
import java.beans.XMLEncoder;
import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * Demonstra XML para persistencia, JavaBeans e comparacao de formatos.
 */
public class ExemploXML {

    public static void main(String[] args) {
        secao1GerarEImprimirXml();
        secao2RequisitosJavaBean();
        secao3SerializableETransient();
        secao4CompararFormatos();
        secao5JsonNoMercado();
        secao6Seguranca();
    }

    private static void secao1GerarEImprimirXml() {
        System.out.println("\n[1 - Gerar e imprimir XML]");
        File arquivo =
                Dados.arquivo("produtos-exemplo.xml");
        List<Produto> produtos =
                Dados.produtosExemplo();

        try (FileOutputStream fos =
                     new FileOutputStream(arquivo);
             BufferedOutputStream bos =
                     new BufferedOutputStream(fos);
             XMLEncoder encoder =
                     new XMLEncoder(bos)) {
            encoder.writeObject(produtos);
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        try {
            for (String linha :
                    Files.readAllLines(
                            arquivo.toPath(),
                            StandardCharsets.UTF_8
                    )) {
                System.out.println("[XML] " + linha);
            }
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        /*
         <object class="persistencia.Produto"> identifica o bean criado.
         <void property="codigo"><int>10</int></void> chama setCodigo(10).
         As propriedades descricao e preco chamam setDescricao/setPreco.
         O XMLEncoder descreve chamadas a construtores e setters do bean.
        */

        System.out.println(
                "[EXPLICACAO] <object class=\"persistencia.Produto\">"
                + " identifica o tipo do objeto."
        );
        System.out.println(
                "[EXPLICACAO] <void property=\"codigo\"><int>10</int>"
                + "</void> representa a chamada setCodigo(10)."
        );
        System.out.println(
                "[EXPLICACAO] descricao e preco tambem sao expressos"
                + " como propriedades JavaBean."
        );
    }

    private static void secao2RequisitosJavaBean() {
        System.out.println("\n[2 - Requisitos JavaBean]");

        /*
         Para XMLEncoder recriar objetos de forma previsivel:
         - a classe deve ser publica;
         - precisa de construtor publico sem parametros;
         - cada propriedade persistida precisa de getter e setter publicos.

         ERRADO: ProdutoSemConstrutorNaoPublico nao tem construtor publico
         sem parametros. O XMLEncoder relata o problema ao ExceptionListener
         e pode produzir uma representacao vazia ou incompleta.
        */

        System.out.println(
                "[EXPLICACAO] XMLEncoder precisa de classe publica,"
                + " construtor publico sem parametros e getters/setters."
        );

        ByteArrayOutputStream bytes =
                new ByteArrayOutputStream();
        ExceptionListener ouvinte =
                excecao -> System.out.println(
                        "[ERRO XMLBEAN] "
                        + excecao.getClass().getSimpleName()
                        + " - "
                        + excecao.getMessage()
                );

        try (XMLEncoder encoder =
                     new XMLEncoder(bytes)) {
            encoder.setExceptionListener(ouvinte);
            encoder.writeObject(
                    new ProdutoSemConstrutorNaoPublico("sem construtor vazio")
            );
        }

        System.out.println(
                "[RESULTADO] XML produzido pelo JavaBean incorreto:"
        );
        imprimirTextoXml(bytes.toByteArray());

        ByteArrayOutputStream bytesPropriedades =
                new ByteArrayOutputStream();

        try (XMLEncoder encoder =
                     new XMLEncoder(bytesPropriedades)) {
            encoder.setExceptionListener(ouvinte);
            encoder.writeObject(
                    new BeanSemSerializable(
                            "propriedade visivel",
                            "campo sem getter"
                    )
            );
        }

        byte[] xmlPropriedades =
                bytesPropriedades.toByteArray();

        System.out.println(
                "[RESULTADO] XML de classe sem Serializable,"
                + " com uma propriedade JavaBean:"
        );
        imprimirTextoXml(xmlPropriedades);

        try (XMLDecoder decoder =
                     new XMLDecoder(
                             new ByteArrayInputStream(xmlPropriedades)
                     )) {
            BeanSemSerializable bean =
                    (BeanSemSerializable) decoder.readObject();

            System.out.println(
                    "[LENDO] valor da propriedade = "
                    + bean.getDescricao()
            );
            System.out.println(
                    "[LENDO] campo sem getter/setter = "
                    + bean.campoInterno
            );
        }

        System.out.println(
                "[EXPLICACAO] BeanSemSerializable nao implementa Serializable"
                + " e mesmo assim XMLEncoder consegue gravar sua propriedade."
        );
        System.out.println(
                "[EXPLICACAO] transient no campo nao exclui uma propriedade"
                + " JavaBean; propriedade sem getter/setter nao e gravada."
        );
        System.out.println(
                "[EXPLICACAO] XMLEncoder pode reportar erros via ExceptionListener;"
                + " o aviso pode aparecer no System.err por padrao."
        );
    }

    private static void imprimirTextoXml(byte[] bytes) {
        String xml =
                new String(bytes, StandardCharsets.UTF_8);

        for (String linha : xml.split("\\R")) {
            if (!linha.isEmpty()) {
                System.out.println("[XML] " + linha);
            }
        }
    }

    private static void secao3SerializableETransient() {
        System.out.println("\n[3 - Serializable e transient]");

        /*
         Diferentemente de ObjectOutputStream, XMLEncoder nao exige que
         a classe implemente Serializable: ele usa as propriedades JavaBean.

         O modificador transient nao e o mecanismo para ocultar uma propriedade
         no XMLEncoder. A classe BeanSemSerializable tem um campo transient
         com getter/setter, que aparece no XML; campo sem getter/setter nao
         aparece como propriedade.
        */

        System.out.println(
                "[RESULTADO] Serializable e exigido pelo ObjectOutputStream,"
                + " mas nao pelo XMLEncoder."
        );
        System.out.println(
                "[RESULTADO] Para XMLEncoder, remova/controle a propriedade"
                + " com os metodos JavaBean; transient no campo nao basta."
        );
    }

    private static void secao4CompararFormatos() {
        System.out.println("\n[4 - Comparar tamanhos e legibilidade]");
        List<Produto> produtos =
                Dados.produtosExemplo();

        File arquivoTexto =
                Dados.arquivo("comparacao-produtos.txt");
        File arquivoDados =
                Dados.arquivo("comparacao-produtos-dados.bin");
        File arquivoObjetos =
                Dados.arquivo("comparacao-produtos-objetos.bin");
        File arquivoXml =
                Dados.arquivo("comparacao-produtos.xml");

        try {
            new ArquivoTextoDireto(
                    "comparacao-produtos.txt"
            ).gravar(produtos);

            try (DataOutputStream dos =
                         new DataOutputStream(
                                 new BufferedOutputStream(
                                         new FileOutputStream(arquivoDados)
                                 )
                         )) {
                for (Produto produto : produtos) {
                    dos.writeInt(produto.getCodigo());
                    dos.writeUTF(produto.getDescricao());
                    dos.writeDouble(produto.getPreco());
                }
            }

            try (ObjectOutputStream oos =
                         new ObjectOutputStream(
                                 new java.io.BufferedOutputStream(
                                         new FileOutputStream(arquivoObjetos)
                                 )
                         )) {
                oos.writeObject(produtos);
            }

            new ArquivoSerializacaoTexto(
                    "comparacao-produtos.xml"
            ).gravar(produtos);
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        System.out.println(
                "FORMATO                 TAMANHO (bytes)   LEGIVEL"
        );
        imprimirLinhaTabela(
                "Texto (Scanner ;)",
                arquivoTexto,
                "sim"
        );
        imprimirLinhaTabela(
                "DataOutputStream",
                arquivoDados,
                "nao"
        );
        imprimirLinhaTabela(
                "ObjectOutputStream",
                arquivoObjetos,
                "nao"
        );
        imprimirLinhaTabela(
                "XML (XMLEncoder)",
                arquivoXml,
                "sim"
        );

        System.out.println(
                "[EXPLICACAO] Texto/XML sao inspecionaveis em editor;"
                + " formatos binarios sao menos legiveis, mas podem ser menores."
        );
    }

    private static void imprimirLinhaTabela(
            String formato,
            File arquivo,
            String legivel
    ) {
        System.out.printf(
                java.util.Locale.ROOT,
                "%-24s %-16d %s%n",
                formato,
                arquivo.length(),
                legivel
        );
    }

    private static void secao5JsonNoMercado() {
        System.out.println("\n[5 - Formato textual comum no mercado]");

        /*
         No mercado, o formato textual mais usado e JSON
         (bibliotecas Gson e Jackson).

         Este material usa apenas recursos do JDK; Gson/Jackson sao citadas
         como referencias e nao sao adicionadas como dependencias.
        */

        System.out.println(
                "[EXPLICACAO] No mercado, o formato textual mais usado e JSON"
                + " (bibliotecas Gson e Jackson)."
        );
        System.out.println(
                "[OBSERVACAO] Este exemplo nao usa bibliotecas externas."
        );
    }

    private static void secao6Seguranca() {
        System.out.println("\n[6 - Seguranca]");

        /*
         AVISO: XMLDecoder executa expressoes representadas no XML.
         Nunca decodifique XML recebido de uma fonte nao confiavel, pois
         o documento pode executar codigo arbitrario.
        */

        System.out.println(
                "[AVISO] XMLDecoder pode executar codigo arbitrario;"
                + " use somente XML de fontes confiaveis."
        );
    }

    private static void imprimirErro(Exception excecao) {
        System.out.println(
                "[ERRO] " + excecao.getClass().getSimpleName()
                + " - " + excecao.getMessage()
        );
    }

    /**
     * JavaBean deliberadamente sem construtor publico sem parametros.
     */
    public static class ProdutoSemConstrutorNaoPublico {
        private String descricao;

        public ProdutoSemConstrutorNaoPublico(String descricao) {
            this.descricao = descricao;
        }

        public String getDescricao() {
            return descricao;
        }

        public void setDescricao(String descricao) {
            this.descricao = descricao;
        }
    }

    /**
     * Demonstra que XMLEncoder usa propriedades, nao Serializable.
     */
    public static class BeanSemSerializable {
        private transient String descricao;
        private String campoInterno;

        public BeanSemSerializable() {
        }

        public BeanSemSerializable(
                String descricao,
                String campoInterno
        ) {
            this.descricao = descricao;
            this.campoInterno = campoInterno;
        }

        public String getDescricao() {
            return descricao;
        }

        public void setDescricao(String descricao) {
            this.descricao = descricao;
        }
    }

}

/*
RESUMO PARA A PROVA
- - XMLEncoder representa beans e suas propriedades em XML legivel.
- - Public class, construtor publico sem parametros e getters/setters sao requisitos.
- - XMLEncoder nao exige Serializable; transient nao substitui controle de propriedades.
- - XMLEncoder usa ExceptionListener para notificar erros de codificacao.
- - XMLDecoder pode executar expressoes: nunca use XML de fonte nao confiavel.
- - JSON e comum em aplicacoes; Gson/Jackson sao bibliotecas externas.
*/
