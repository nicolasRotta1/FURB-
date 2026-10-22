import java.util.ArrayList;

public class Pedido {
    private Cliente comprador;
    private ArrayList<ItemCardapio> itensCardapio;
    private Endereco endereco;

    public Pedido(Cliente comprador, String rua, int numero) {
        setComprador(comprador);
        this.endereco = new Endereco(rua, numero);
        this.itensCardapio = new ArrayList<>();
    }


    public void adicionarItem(ItemCardapio i){
        if (i == null) {
            throw new IllegalArgumentException("Item inválido");
        }

        if (itensCardapio.contains(i)) {
            throw new IllegalStateException("Item já incluído no pedido");
        }

        if (itensCardapio.size() >= 8) {
            throw new IllegalStateException("Pedido lotado");
        }

        itensCardapio.add(i);
    }

    public void removerItem(ItemCardapio i){
        if (!itensCardapio.contains(i)) {
            throw new IllegalStateException("Item não encontrado no pedido");
        }

        itensCardapio.remove(i);
    }

    public double calcularValorTotal(){
        double total = 0;

        for (ItemCardapio item : itensCardapio) {
            total += item.calcularPreco();
        }

        return total;
    }

    public double calcularTotalImpostos(){
        double total = 0;

        for (ItemCardapio item : itensCardapio) {
            if (item instanceof Tributavel) {
                total += ((Tributavel)item).calcularImposto();
            }
        }

       return total;
    }


    public Cliente getComprador() {
        return comprador;
    }

    public void setComprador(Cliente comprador) {
        if (comprador == null) {
            throw new IllegalArgumentException("Comprador Obrigatório");
        }
        this.comprador = comprador;
    }

    public String getRuaEntrega(){
        return endereco.getRua();
    }

    public int getNumeroEntrega(){
        return endereco.getNumero();
    }

    public ArrayList<ItemCardapio> getItens(){
        return itensCardapio;
    }

    



    
}
