import java.io.Serializable;

public class Abastecimento implements Serializable {
    private String posto;
    private double litros;
    private double valorTotal;

    public Abastecimento(String posto, double litros, double valorTotal){
        this.posto = posto;
        setLitros(litros);
        this.valorTotal = valorTotal;
    }

    public double calcularPrecoLitro(){
        return valorTotal / litros;
    }
    public String getPosto() {
        return posto;
    }

    public void setPosto(String posto) {
        this.posto = posto;
    }

    public double getLitros() {
        return litros;
    }

    public void setLitros(double litros) {
        if (litros <= 0) {
            throw new IllegalArgumentException("A quantidade de litros deve ser maior que zero");
        }
        this.litros = litros;
    }

    public double getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(double valorTotal) {
        this.valorTotal = valorTotal;
    }


    
    
}
