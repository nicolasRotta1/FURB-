public abstract class ItemCardapio {
    private static int totalItens = 1;
    private int codigo;
    private String descricao;
    private double precoBase;

    public ItemCardapio(String descricao, double precoBase) {
        this.codigo = totalItens;
        this.descricao = descricao;
        if (precoBase <= 0) {
            throw new IllegalArgumentException("Preço base inválido");
        }
        this.precoBase = precoBase;
        totalItens++;
    }


    public abstract double calcularPreco();


    @Override
    public String toString() {
        return (codigo + " - " + descricao + " - R$" + calcularPreco());
    }



    public static int getTotalItens() {
        return totalItens;
    }

    public int getCodigo() {
        return codigo;
    }

    public String getDescricao() {
        return descricao;
    }

    public double getPrecoBase() {
        return precoBase;
    }

        

}
