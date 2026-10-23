package A.A1;
public class Senha {
    private int numero;
    private String setor;
    private static int totalEmitidas;



    public Senha(String setor) {
        if (setor == null || setor.isEmpty()) {
            throw new IllegalArgumentException("Setor Obrigatório");
        }
        this.numero = ++totalEmitidas;
        this.setor = setor;
    }




    public int getNumero() {
        return numero;
    }

    public String getSetor() {
        return setor;
    }

    public static int getTotalEmitidas() {
        return totalEmitidas;
    }


    @Override
    public String toString() {
        return (numero + " - " + setor);
    }

    
    
    
}
