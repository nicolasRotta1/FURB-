package persistencia;

/**
 * Versao do Produto que nao implementa Serializable.
 * Ela sera usada em exemplos que precisam provocar NotSerializableException.
 */
public class ProdutoNaoSerializavel {
    private int codigo;
    private String descricao;
    private double preco;

    public ProdutoNaoSerializavel() {
    }

    public ProdutoNaoSerializavel(int codigo, String descricao, double preco) {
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
        return String.format(
                java.util.Locale.ROOT,
                "%d - %s - R$ %.2f",
                codigo,
                descricao,
                preco
        );
    }

    public static void main(String[] args) {
        ProdutoNaoSerializavel produto =
                new ProdutoNaoSerializavel(10, "Mouse sem fio", 89.90);
        System.out.println("[RESULTADO] " + produto);
    }
}

/*
RESUMO PARA A PROVA
- - Esta classe nao implementa java.io.Serializable.
- - ObjectOutputStream lanca NotSerializableException ao tentar grava-la.
- - Ter getters/setters nao torna um objeto serializavel.
- - O equals nao importa: a classe precisa implementar Serializable.
*/
