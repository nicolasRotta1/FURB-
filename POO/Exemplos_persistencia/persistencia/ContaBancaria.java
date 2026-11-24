package persistencia;

import java.io.Serializable;

/**
 * Conta bancaria simples para demonstrar a serializacao de objetos.
 */
public class ContaBancaria implements Serializable {
    private static final long serialVersionUID = 1L;

    private String numero;
    private String titular;
    private double saldo;

    public ContaBancaria() {
    }

    public ContaBancaria(String numero, String titular, double saldo) {
        this.numero = numero;
        this.titular = titular;
        this.saldo = saldo;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getTitular() {
        return titular;
    }

    public void setTitular(String titular) {
        this.titular = titular;
    }

    public double getSaldo() {
        return saldo;
    }

    public void setSaldo(double saldo) {
        this.saldo = saldo;
    }

    @Override
    public String toString() {
        return numero + " - " + titular + " - R$ "
                + String.format(
                        java.util.Locale.ROOT,
                        "%.2f",
                        saldo
                );
    }

    public static void main(String[] args) {
        ContaBancaria conta =
                new ContaBancaria("1", "Lucas", 300.0);
        System.out.println("[RESULTADO] " + conta);
    }
}

/*
RESUMO PARA A PROVA
- - Serializable e uma interface marcadora sem metodos.
- - ObjectOutputStream grava os campos de instancia serializaveis.
- - serialVersionUID explicito ajuda a controlar compatibilidade.
- - Campos estaticos nao fazem parte do estado individual serializado.
*/
