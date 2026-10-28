package C.Setup;

public class Peca extends ItemSetup implements ComGarantia{
    private int quantidade;

    public Peca(String descricao, double precoBase, int quantidade) {
        super(descricao, precoBase);
       if(quantidade <= 0){
            throw new IllegalArgumentException("Quantidade inválida.");
        }
        this.quantidade = quantidade;
    }
    
    

    @Override
    public double calcularPreco() {
        double preco = getPrecoBase() * quantidade;
        if (quantidade >= 3) {
            preco *= 0.9; // Aplica desconto de 10%
        }
        return preco;
    }

    @Override
    public double calcularGarantiaEstendida() {
        return calcularPreco() * 0.15; 
    }


    public int getQuantidade() {
        return quantidade;
    }

}
