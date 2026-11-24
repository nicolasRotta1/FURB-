package persistencia;

import java.io.Serializable;
import java.util.Locale;

/**
 * Representa um produto de uma loja e pode ser gravado em arquivos.
 */
public class Produto implements Serializable {
    private int codigo;
    private String descricao;
    private double preco;

    /**
     * Identificador de versao usado na deserializacao para controlar
     * compatibilidade entre diferentes versoes da classe.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Construtor sem parametros exigido pelo XMLEncoder e pelo padrao JavaBean.
     */
    public Produto() {
    }

    /**
     * Construtor completo usado para criar produtos nos exemplos.
     */
    public Produto(int codigo, String descricao, double preco) {
        this.codigo = codigo;
        this.descricao = descricao;
        this.preco = preco;
    }

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public double getPreco() {
        return preco;
    }

    public void setPreco(double preco) {
        this.preco = preco;
    }

    @Override
    public String toString() {
        // Locale.ROOT evita que o separador decimal dependa da configuracao regional.
        return String.format(
                Locale.ROOT,
                "%d - %s - R$ %.2f",
                codigo,
                descricao,
                preco
        );
    }

    public static void main(String[] args) {
        Produto produto = new Produto(10, "Mouse sem fio", 89.90);
        System.out.println("[RESULTADO] " + produto);
    }
}

/*
RESUMO PARA A PROVA
- - Serializable permite gravar o objeto com ObjectOutputStream.
- - serialVersionUID controla a compatibilidade entre versoes da classe.
- - O construtor sem parametros e os getters/setters seguem o padrao JavaBean.
- - XMLEncoder precisa do construtor sem parametros e dos metodos bean.
- - Locale.ROOT mantem o ponto como separador decimal no toString().
*/
