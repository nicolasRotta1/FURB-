public class Main {
    public static void main(String[] args) {
        Cliente cliente1= new Cliente("Nicolau", "99909-9890");

        ItemCardapio item1 = new Prato("Risoto de cogumelos", 45, 2);
        ItemCardapio item2 = new Bebida("Suco de uva", 10, 6);
        ItemCardapio item3 = new Bebida("Água com gás", 5, 2);

        Pedido pedido1 = new Pedido(cliente1, "Rua XV de Novembro", 1200);
        pedido1.adicionarItem(item1);
        pedido1.adicionarItem(item2);
        pedido1.adicionarItem(item3);

        for (ItemCardapio item : pedido1.getItens()) {
            System.out.println(item.toString());
        }

        try {
            pedido1.adicionarItem(item1);
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }

        System.out.println("Rua de Entrega: "+pedido1.getRuaEntrega() + " - Comprador: " + pedido1.getComprador().getNome() + " - Valor total: " +
         pedido1.calcularValorTotal() + " - total impostos: "+pedido1.calcularTotalImpostos());


        // Testes
        //pedido1.adicionarItem(null);
        //pedido1.removerItem(new Prato("Macarronada", 20, 2));
        //ItemCardapio item4 = new Prato("a", 0, 0);
        //ItemCardapio item5 = new Bebida("suco", 1, 0);

        //while (true) {
        //    pedido1.adicionarItem(new Prato(null, 1, 1));
        //}
    }
}
