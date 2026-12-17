package persistencia;

import java.io.Serializable;

/**
 * Veiculo simples para demonstrar a serializacao de objetos.
 */
public class Veiculo implements Serializable {
    private static final long serialVersionUID = 1L;

    private String placa;
    private String proprietario;

    public Veiculo() {
    }

    public Veiculo(String placa, String proprietario) {
        this.placa = placa;
        this.proprietario = proprietario;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public String getProprietario() {
        return proprietario;
    }

    public void setProprietario(String proprietario) {
        this.proprietario = proprietario;
    }

    @Override
    public String toString() {
        return placa + " - " + proprietario;
    }

    public static void main(String[] args) {
        Veiculo veiculo =
                new Veiculo("MIE-3932", "Anderson");
        System.out.println("[RESULTADO] " + veiculo);
    }
}

/*
RESUMO PARA A PROVA
- - A classe implementa Serializable para permitir ObjectOutputStream.
- - Os campos de instancia sao restaurados durante readObject().
- - Um objeto referenciado tambem precisa ser serializavel.
- - Campos static nao pertencem ao estado serializado do objeto.
*/
