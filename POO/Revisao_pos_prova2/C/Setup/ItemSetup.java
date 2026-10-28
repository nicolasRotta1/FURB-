package C.Setup;

public abstract class ItemSetup {
    private static int totalItens;
    private int codigo;
    private String descricao;
    private double precoBase;

    public ItemSetup(String descricao, double precoBase) {
        if(precoBase <= 0){
            throw new IllegalArgumentException("Preço base inválido.");
        }

        this.codigo = ++totalItens;
        this.descricao = descricao;
        this.precoBase = precoBase;
    }

    public abstract double calcularPreco();

    @Override 
    public String toString() { 
        return getCodigo() + " - " + getDescricao() + " - R$ " + calcularPreco(); 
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
