package C.Setup;

public class Main {
    public static void main(String[] args) {
        System.out.println("Itens criados: " + ItemSetup.getTotalItens());

        Cliente cliente = new Cliente("Marina Souza", "123.456.789-00");
        Orcamento orcamento = new Orcamento(cliente, "Blumenau", 7);

        ItemSetup placaVideo = new Peca("Placa de vídeo", 2500.0, 1);
        ItemSetup monitor = new Peca("Monitor 27 polegadas", 1200.0, 3);
        ItemSetup montagem = new Montagem("Montagem e cabeamento", 80.0, 2);

        orcamento.adicionarItem(placaVideo);
        orcamento.adicionarItem(monitor);
        orcamento.adicionarItem(montagem);

        ItemSetup sistemaOperacional = new Software("Sistema operacional", 300.0, 2);
        orcamento.adicionarItem(sistemaOperacional);

        System.out.println("Solicitante: " + orcamento.getSolicitante().getNome());
        System.out.println("Entrega: " + orcamento.getCidadeEntrega() + ", em " + orcamento.getPrazoEntrega() + " dias");

        for (ItemSetup item : orcamento.getItens()) {
            System.out.println(item);
        }

        System.out.printf("Valor total: R$ %.1f%n", orcamento.calcularValorTotal());
        System.out.printf("Garantia estendida: R$ %.1f%n", orcamento.calcularTotalGarantia());

        try {
            orcamento.adicionarItem(placaVideo);
        } catch (IllegalStateException e) {
            System.out.println("Erro: " + e.getMessage());
        }

        try {
            ItemSetup montagemInvalida = new Montagem("Montagem inválida", 80.0, 0);
            orcamento.adicionarItem(montagemInvalida);
        } catch (IllegalArgumentException e) {
            System.out.println("Erro: " + e.getMessage());
        }

        System.out.println(orcamento.getItens());

        // Se a garantia não chegou a R$ 951,0, isso indica que o instanceof usado em Orcamento não reconheceu
        // Software como sendo um comGarantia, ou seja, a verificação de tipo não está cobrindo a nova classe.
        // O problema não é o cálculo em si, e sim o teste de tipo usado no laço do orçamento.
        System.out.println("Itens criados: " + ItemSetup.getTotalItens());
    }
}
