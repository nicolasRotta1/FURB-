package persistencia;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.io.StreamCorruptedException;
import java.util.ArrayList;
import java.util.List;

/**
 * Demonstra regras e armadilhas da serializacao binaria de objetos.
 */
public class ExemploSerializacao {

    public static void main(String[] args) {
        secao1ExemploDaAula();
        secao2Regras();
        secao3TabelaExcecoes();
        secao4SerialVersionUid();
        secao5CabecalhoDuplicado();
        secao6CompararTamanhos();
        secao7AvisoDeSeguranca();
    }

    private static void secao1ExemploDaAula() {
        System.out.println("\n[1 - Exemplo da aula]");
        File arquivo =
                Dados.arquivo("objetos-aula.bin");

        try (ObjectOutputStream oos =
                     new ObjectOutputStream(
                             new BufferedOutputStream(
                                     new FileOutputStream(arquivo)
                             )
                     )) {
            oos.writeObject("Objeto String");
            oos.writeObject(
                    new ContaBancaria("1", "Lucas", 300.0)
            );
            oos.writeObject(
                    new Veiculo("MIE-3932", "Anderson")
            );

            System.out.println(
                    "[GRAVANDO] String, ContaBancaria e Veiculo"
                    + " com tres writeObject()."
            );
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        try (ObjectInputStream ois =
                     new ObjectInputStream(
                             new BufferedInputStream(
                                     new FileInputStream(arquivo)
                             )
                     )) {
            // readObject() retorna Object, por isso cada leitura e convertida.
            String texto =
                    (String) ois.readObject();
            ContaBancaria conta =
                    (ContaBancaria) ois.readObject();
            Veiculo veiculo =
                    (Veiculo) ois.readObject();

            System.out.println("[LENDO] " + texto);
            System.out.println("[LENDO] " + conta);
            System.out.println("[LENDO] " + veiculo);
        } catch (IOException | ClassNotFoundException excecao) {
            imprimirErro(excecao);
        }
    }

    private static void secao2Regras() {
        System.out.println("\n[2 - Regras de serializacao]");

        System.out.println(
                "[RESULTADO] Serializable e uma interface marcadora:"
                + " nao declara metodos."
        );

        File arquivoContador =
                Dados.arquivo("contador-serializado.bin");
        try {
            ContadorSerializavel.contador = 7;

            try (ObjectOutputStream oos =
                         new ObjectOutputStream(
                                 new FileOutputStream(arquivoContador)
                         )) {
                oos.writeObject(
                        new ContadorSerializavel("exemplo")
                );
            }

            ContadorSerializavel.contador = 99;

            try (ObjectInputStream ois =
                         new ObjectInputStream(
                                 new FileInputStream(arquivoContador)
                         )) {
                ContadorSerializavel lido =
                        (ContadorSerializavel) ois.readObject();

                System.out.println(
                        "[STATIC] contador antes da gravacao=7;"
                        + " valor atual antes da leitura=99;"
                        + " apos readObject="
                        + ContadorSerializavel.contador
                );
                System.out.println(
                        "[STATIC] nome de instancia lido = "
                        + lido.nome
                );
            }
        } catch (IOException | ClassNotFoundException excecao) {
            imprimirErro(excecao);
        }

        File arquivoCredencial =
                Dados.arquivo("credencial-serializada.bin");
        try {
            try (ObjectOutputStream oos =
                         new ObjectOutputStream(
                                 new FileOutputStream(arquivoCredencial)
                         )) {
                oos.writeObject(
                        new CredencialSerializavel("senha-secreta", 1234)
                );
            }

            try (ObjectInputStream ois =
                         new ObjectInputStream(
                                 new FileInputStream(arquivoCredencial)
                         )) {
                CredencialSerializavel lida =
                        (CredencialSerializavel) ois.readObject();

                System.out.println(
                        "[TRANSIENT] senha apos leitura = "
                        + lida.senha
                );
                System.out.println(
                        "[TRANSIENT] codigoAcesso apos leitura = "
                        + lida.codigoAcesso
                );
            }
        } catch (IOException | ClassNotFoundException excecao) {
            imprimirErro(excecao);
        }

        File arquivoSemSerializacao =
                Dados.arquivo("nao-serializavel.bin");

        try (ObjectOutputStream oos =
                     new ObjectOutputStream(
                             new FileOutputStream(arquivoSemSerializacao)
                     )) {
            oos.writeObject(
                    new ProdutoNaoSerializavel(
                            10,
                            "Mouse",
                            89.90
                    )
            );
        } catch (NotSerializableException excecao) {
            System.out.println(
                    "[EXCECAO] " + excecao.getClass().getName()
                    + " - " + excecao.getMessage()
            );
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        File arquivoComAtributo =
                Dados.arquivo("atributo-nao-serializavel.bin");

        try (ObjectOutputStream oos =
                     new ObjectOutputStream(
                             new FileOutputStream(arquivoComAtributo)
                     )) {
            oos.writeObject(
                    new ObjetoComAtributoNaoSerializavel(
                            new DetalheNaoSerializavel("detalhe")
                    )
            );
        } catch (NotSerializableException excecao) {
            System.out.println(
                    "[EXCECAO] " + excecao.getClass().getName()
                    + " - " + excecao.getMessage()
            );
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }
    }

    private static void secao3TabelaExcecoes() {
        System.out.println("\n[3 - Tabela de excecoes]");

        /*
         Excecao                    Quando ocorre
         ClassNotFoundException     classe do objeto nao esta disponivel ao ler
         NotSerializableException  objeto ou campo nao implementa Serializable
         InvalidClassException      classe local e fluxo tem versoes incompativeis
         StreamCorruptedException   cabecalho ou estrutura do fluxo esta invalida
        */

        System.out.println(
                "[TABELA] ClassNotFoundException | classe nao encontrada ao ler"
        );
        System.out.println(
                "[TABELA] NotSerializableException | objeto/campo nao serializavel"
        );
        System.out.println(
                "[TABELA] InvalidClassException | versao ou estrutura incompativel"
        );
        System.out.println(
                "[TABELA] StreamCorruptedException | cabecalho/fluxo corrompido"
        );
    }

    private static void secao4SerialVersionUid() {
        System.out.println("\n[4 - serialVersionUID]");

        /*
         serialVersionUID explicito: o programador escolhe e mantem o valor
         para controlar a compatibilidade da classe.

         Sem declaracao explicita, a JVM calcula um UID a partir da estrutura
         da classe. Alteracoes em campos, metodos ou outros detalhes podem
         alterar esse numero, mesmo quando os dados antigos ainda parecem
         compativeis. Declarar o UID evita mudancas acidentais no identificador.

         Como reproduzir InvalidClassException:
         1. Compile uma classe serializavel com serialVersionUID = 1L.
         2. Execute somente a parte que grava um objeto dessa classe.
         3. Altere a constante para serialVersionUID = 2L e recompile.
         4. Execute somente a parte que le o arquivo criado no passo 2.
         5. ObjectInputStream lanca InvalidClassException por UID diferente.
        */

        System.out.println(
                "[EXPLICACAO] UID explicito e estavel; UID automatico depende"
                + " da estrutura da classe."
        );
        System.out.println(
                "[EXPLICACAO] Mude 1L para 2L entre a gravacao e leitura"
                + " para reproduzir InvalidClassException."
        );
    }

    private static void secao5CabecalhoDuplicado() {
        System.out.println("\n[5 - Cabecalho duplicado]");
        File arquivo =
                Dados.arquivo("objetos-cabecalho-duplicado.bin");

        try (ObjectOutputStream oos =
                     new ObjectOutputStream(
                             new FileOutputStream(arquivo)
                     )) {
            oos.writeObject(
                    new Produto(10, "Mouse sem fio", 89.90)
            );
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        // ERRADO: cada ObjectOutputStream novo grava outro cabecalho AC ED 00 05.
        try (ObjectOutputStream oos =
                     new ObjectOutputStream(
                             new FileOutputStream(arquivo, true)
                     )) {
            oos.writeObject(
                    new Produto(20, "Teclado mecanico", 249.00)
            );
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        System.out.println("[HEX] Espera-se ver AC ED 00 05 duas vezes:");
        Dados.imprimirHex(arquivo);

        try (ObjectInputStream ois =
                     new ObjectInputStream(
                             new FileInputStream(arquivo)
                     )) {
            System.out.println(
                    "[LENDO] Primeiro objeto = "
                    + ois.readObject()
            );

            try {
                System.out.println(
                        "[LENDO] Segundo objeto = "
                        + ois.readObject()
                );
            } catch (StreamCorruptedException excecao) {
                System.out.println(
                        "[ERRADO] " + excecao.getClass().getName()
                        + " - " + excecao.getMessage()
                );
            }
        } catch (IOException | ClassNotFoundException excecao) {
            imprimirErro(excecao);
        }

        // CERTO: a classe ArquivoSerializacaoBinaria le a lista,
        // adiciona em memoria e regrava tudo com um unico cabecalho.
        ArquivoSerializacaoBinaria correto =
                new ArquivoSerializacaoBinaria("objetos-cabecalho-certo.bin");

        try {
            List<Produto> produtos =
                    new ArrayList<Produto>();
            produtos.add(new Produto(10, "Mouse sem fio", 89.90));
            correto.gravar(produtos);
            correto.acrescentar(
                    new Produto(20, "Teclado mecanico", 249.00)
            );

            System.out.println(
                    "[CERTO] Lista lida depois de acrescentar e regravar:"
            );

            for (Produto produto : correto.ler()) {
                System.out.println("[RESULTADO] " + produto);
            }
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }
    }

    private static void secao6CompararTamanhos() {
        System.out.println("\n[6 - Comparacao de tamanhos]");
        List<Produto> produtos =
                Dados.produtosExemplo();
        File arquivoSerializado =
                Dados.arquivo("tamanho-serializado.bin");
        File arquivoDados =
                Dados.arquivo("tamanho-dados.bin");

        try (ObjectOutputStream oos =
                     new ObjectOutputStream(
                             new BufferedOutputStream(
                                     new FileOutputStream(arquivoSerializado)
                             )
                     )) {
            oos.writeObject(produtos);
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        try (DataOutputStream dos =
                     new DataOutputStream(
                             new BufferedOutputStream(
                                     new FileOutputStream(arquivoDados)
                             )
                     )) {
            for (Produto produto : produtos) {
                dos.writeInt(produto.getCodigo());
                dos.writeUTF(produto.getDescricao());
                dos.writeDouble(produto.getPreco());
            }
        } catch (IOException excecao) {
            imprimirErro(excecao);
        }

        System.out.println(
                "[RESULTADO] ObjectOutputStream = "
                + arquivoSerializado.length()
                + " bytes (a aula apresenta cerca de 252)"
        );
        System.out.println(
                "[RESULTADO] DataOutputStream = "
                + arquivoDados.length()
                + " bytes (a aula apresenta cerca de 92)"
        );
        System.out.println(
                "[EXPLICACAO] O tamanho exato varia com nomes e dados;"
                + " os valores medidos ficam proximos aos da aula."
        );
        System.out.println(
                "[EXPLICACAO] Serializacao inclui metadados como nome da classe,"
                + " nomes/tipos dos campos e referencias; DataOutputStream grava"
                + " apenas os valores no layout combinado."
        );
    }

    private static void secao7AvisoDeSeguranca() {
        System.out.println("\n[7 - Seguranca]");

        /*
         AVISO: desserialize somente arquivos de fontes confiaveis.
         Um arquivo malicioso pode instanciar objetos arbitrarios durante
         a leitura e explorar codigo executado por classes carregadas.
        */

        System.out.println(
                "[AVISO] Desserialize somente arquivos de fontes confiaveis;"
                + " arquivos maliciosos podem instanciar objetos e executar codigo."
        );
    }

    private static void imprimirErro(Exception excecao) {
        System.out.println(
                "[ERRO] " + excecao.getClass().getSimpleName()
                + " - " + excecao.getMessage()
        );
    }

    private static class ContadorSerializavel
            implements Serializable {
        private static final long serialVersionUID = 1L;
        private static int contador;
        private String nome;

        private ContadorSerializavel(String nome) {
            this.nome = nome;
        }
    }

    private static class CredencialSerializavel
            implements Serializable {
        private static final long serialVersionUID = 1L;
        private transient String senha;
        private transient int codigoAcesso;

        private CredencialSerializavel(
                String senha,
                int codigoAcesso
        ) {
            this.senha = senha;
            this.codigoAcesso = codigoAcesso;
        }
    }

    private static class DetalheNaoSerializavel {
        private String descricao;

        private DetalheNaoSerializavel(String descricao) {
            this.descricao = descricao;
        }
    }

    // O campo nao serializavel e intencional para demonstrar a excecao em runtime.
    @SuppressWarnings("serial")
    private static class ObjetoComAtributoNaoSerializavel
            implements Serializable {
        private static final long serialVersionUID = 1L;
        private DetalheNaoSerializavel detalhe;

        private ObjetoComAtributoNaoSerializavel(
                DetalheNaoSerializavel detalhe
        ) {
            this.detalhe = detalhe;
        }
    }
}

/*
RESUMO PARA A PROVA
- - Serializable e uma interface marcadora sem metodos.
- - Campos static e transient nao sao gravados como estado do objeto.
- - Todo objeto alcançado durante a serializacao tambem deve ser serializavel.
- - writeObject() grava um cabecalho; nao crie outro ObjectOutputStream para append.
- - serialVersionUID controla compatibilidade; divergencia pode causar InvalidClassException.
- - ObjectOutputStream guarda metadados alem dos valores, por isso tende a ser maior.
- - Desserialize somente dados confiaveis.
*/


