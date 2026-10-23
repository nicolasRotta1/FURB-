package A.A1;
public class Main {

    public static void main(String[] args) {
        System.out.println(Senha.getTotalEmitidas());

        Senha senha1 = new Senha("Caixa");
        Senha senha2 = new Senha("Gerencia");
        Senha senha3 = new Senha("Caixa");
        Senha senha4 = new Senha("Gerencia");

        System.out.println(senha1);
        System.out.println(senha2);
        System.out.println(senha3);


        try {
            Senha senha5 = new Senha("");
        } catch (IllegalArgumentException e) {
            System.out.println("Erro: " + e.getMessage());
        }
        
        System.out.println(senha4);
        System.out.println("Emitidas: " + Senha.getTotalEmitidas());
    }

    // R:

    /* 1)
      O totaEmitidas precisa ser static, pois é um atributo da classe e não do objeto. se não fosse static,
       cada objeto teria seu próprio totalEmitidas, e não seria possível contar o total de senhas emitidas, sempre seria 1.  
    */

    /* 2)
       O getTotalEmitidas tambem precisa ser static, pois ele acessa um atributo da classe (totalEmitidas) e não de um objeto específico.
        Se não fosse static, seria necessário criar uma instância da classe Senha para chamar o método, o que não faz sentido.
    */

    /* 3)
        O contador precisa ser incrementado depois da validação do setor, pois se o setor for inválido,
         a senha não será emitida e o contador não deve ser incrementado, 
         se fosse feito antes da validação o contador seria incrementado mesmo com uma senha inválida.
    */

}
