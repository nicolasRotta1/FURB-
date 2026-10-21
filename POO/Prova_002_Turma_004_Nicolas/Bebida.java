public class Bebida extends ItemCardapio implements Tributavel {
    private int unidades;

    public Bebida(String descricao, double precoBase, int unidades) {
        super(descricao, precoBase);
        if (unidades <= 0) {
            throw new IllegalArgumentException("quantidade de unidades inválida");
        }
        this.unidades = unidades;
    }

    @Override
    public double calcularPreco() {
        double preco = getPrecoBase() * unidades;

        if (unidades >= 6) {
            return preco  * 0.85;
        }

        return preco;
    }

    @Override
    public double calcularImposto() {
        return calcularPreco() * 0.12;
    }

    public int getUnidades() {
        return unidades;
    }


    
    
    
}
