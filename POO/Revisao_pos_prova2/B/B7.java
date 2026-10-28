package B;

public class B7 {
    private String codigo;
    private String descricao;
    private double preco;

    public B7(String codigo, String descricao, double preco) {
        this.codigo = codigo;
        this.descricao = descricao;
        this.preco = preco;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescricao() {
        return descricao;
    }

    public double calcularPreco() {
        return preco;
    }

    
    public String tostring() { 
        return getCodigo() + " - " + getDescricao() + " - R$ " + calcularPreco(); 
    } 

    public static void main(String[] args) {
        B7 item1 = new B7("001", "Produto A", 10.0);

        System.out.println(item1);
    }
}


/* 
 1) O Codigo sem override não vai dar erro, mas é uma boa pratica colocar o override, 
 pois ele indica explicitamente que o metodo esta sobrescrevendo um metodo da classe pai.
 e se botar um override e não tiver nenhum metodo parecido na classe pai vai dar erro,
pois ele vai indicar que o metodo não esta sobrescrevendo nenhum metodo da classe pai, 
 e isso é um erro.


 2) os resultados vão ser iguais, pois o metodo toString() da classe Object é chamado 
 quando se imprime um objeto,


 3)     
    @Override
    public String tostring() { 
        return getCodigo() + " - " + getDescricao() + " - R$ " + calcularPreco(); 
    } 

*/




