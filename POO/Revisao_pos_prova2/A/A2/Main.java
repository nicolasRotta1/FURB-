package A.A2;

import java.util.ArrayList;

public class Main {

    public static void main(String[] args) {
        Midia f = new Filme("Interestelar", 20.0);
        Midia s = new Serie("Dark", 15.0, 3);
        Midia d = new Documentario("Planeta Terra", 25.0);

        // Se declara midia pois é mais facil de usar o polimorfismo, mas poderia ser declarado como Filme, Serie e Documentario, 
        // quando tem uma lista se usa a classe mais generica.
        ArrayList<Midia> catalogo = new ArrayList<>();
        catalogo.add(f);
        catalogo.add(s);
        catalogo.add(d);

        double totalLegenda = 0;

        // 2) Não iria mudar, pois ele so estava pegando os que era instancia de Serie;
        // 3) vai o tipo Legendavel, pois ele é o que tem o metodo calcularCustoLegenda, e não a classe Serie.
        for (Midia m : catalogo) {
            if (m instanceof Legendavel) {
                totalLegenda += ((Legendavel) m).calcularCustoLegenda();
            }
        }

        System.out.println("Total de custo de legendas: " + totalLegenda);
    }
}
