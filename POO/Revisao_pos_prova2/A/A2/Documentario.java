package A.A2;

public class Documentario extends Midia implements Legendavel {

    public Documentario(String descricao, double precoBase) {
        super(descricao, precoBase);
    }

    @Override
    double calcularPreco() {
        return getPrecoBase();
    }

    @Override
    public double calcularCustoLegenda() {
        return getPrecoBase() * 0.10;
    }

}
