package C.Setup;

import java.util.ArrayList;

public class Orcamento {
    private Cliente solicitante;
    private Entrega entrega;
    private ArrayList<ItemSetup> itens;

    public Orcamento(Cliente solicitante, String cidade, int prazoDias) {
        setSolicitante(solicitante);
        this.entrega = new Entrega(cidade, prazoDias);
        this.itens = new ArrayList<>();
    }

    public void adicionarItem(ItemSetup item) {
        if (item == null) {
            throw new IllegalArgumentException("Item inválido");
        }

        if (itens.contains(item)) {
            throw new IllegalStateException("Item já incluído no orçamento");
        }

        if (itens.size() >= 5) {
            throw new IllegalStateException("Orçamento lotado");
        }

        itens.add(item);
    }

    public void removerItem(ItemSetup item) {
        if (item == null) {
            throw new IllegalStateException("Item não encontrado no orçamento");
        }

        if (!itens.contains(item)) {
            throw new IllegalStateException("Item não encontrado no orçamento");
        }

        itens.remove(item);
    }

    public double calcularValorTotal() {
        double total = 0;
        for (ItemSetup item : itens) {
            total += item.calcularPreco();
        }
        return total;
    }

    // Não para peça pois vai que no futuro tenha mais itens com garantia,
    //  então é melhor deixar genérico
    public double calcularTotalGarantia() {
        double totalGarantia = 0;
        for (ItemSetup item : itens) {
            if (item instanceof ComGarantia) {
                totalGarantia += ((ComGarantia) item).calcularGarantiaEstendida();
            }
        }
        return totalGarantia;
    }

    public Cliente getSolicitante() {
        return solicitante;
    }

    public void setSolicitante(Cliente solicitante) {
        if (solicitante == null) {
            throw new IllegalArgumentException("Solicitante obrigatório");
        }
        this.solicitante = solicitante;
    }

    public String getCidadeEntrega() {
        return entrega.getCidade();
    }

    public int getPrazoEntrega() {
        return entrega.getPrazoDias();
    }

    public ArrayList<ItemSetup> getItens() {
        return itens;
    }
}
