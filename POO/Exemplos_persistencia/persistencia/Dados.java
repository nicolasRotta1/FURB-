package persistencia;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * Utilitarios compartilhados pelos exemplos de persistencia.
 */
public class Dados {
    /**
     * Retorna a pasta relativa dados/ e a cria antes do uso.
     * Caminhos relativos permitem executar o projeto em sistemas diferentes.
     * A falha e explicita para que os exemplos nao tentem gravar em uma pasta inexistente.
     */
    public static File pasta() {
        File pasta = new File("dados");

        if (!pasta.exists() && !pasta.mkdirs() && !pasta.isDirectory()) {
            throw new IllegalStateException(
                    "Nao foi possivel criar a pasta de dados: "
                    + pasta.getAbsolutePath()
            );
        }

        if (!pasta.isDirectory()) {
            throw new IllegalStateException(
                    "O caminho de dados existe, mas nao e uma pasta: "
                    + pasta.getAbsolutePath()
            );
        }

        return pasta;
    }

    /**
     * Monta o caminho de um arquivo dentro da pasta dados/.
     */
    public static File arquivo(String nome) {
        return new File(pasta(), nome);
    }

    /**
     * Fornece tres produtos de exemplo sem acentos nas descricoes.
     * Isso deixa o tamanho dos bytes previsivel nos exemplos didaticos.
     */
    public static List<Produto> produtosExemplo() {
        List<Produto> produtos = new ArrayList<Produto>();

        produtos.add(new Produto(10, "Mouse sem fio", 89.90));
        produtos.add(new Produto(20, "Teclado mecanico", 249.00));
        produtos.add(new Produto(30, "Monitor 24 polegadas", 899.99));

        return produtos;
    }

    /**
     * Le o arquivo e imprime os bytes em hexadecimal, 16 por linha.
     * O numero inicial de cada linha informa o deslocamento a partir do byte zero.
     */
    public static void imprimirHex(File arquivo) {
        try {
            byte[] bytes = Files.readAllBytes(arquivo.toPath());

            for (int i = 0; i < bytes.length; i += 16) {
                System.out.printf("%08X  ", i);

                int fim = Math.min(i + 16, bytes.length);

                for (int posicao = i; posicao < fim; posicao++) {
                    System.out.printf("%02X ", bytes[posicao] & 0xff);
                }

                for (int posicao = fim; posicao < i + 16; posicao++) {
                    System.out.print("   ");
                }

                System.out.println();
            }
        } catch (IOException excecao) {
            System.out.println(
                    "[ERRO] " + excecao.getClass().getSimpleName()
                    + " - " + excecao.getMessage()
            );
        }
    }

    public static void main(String[] args) {
        File arquivo = arquivo("dados-demo.bin");

        try {
            Files.write(arquivo.toPath(), new byte[]{0x10, 0x20, 0x30, 0x40});
            System.out.println("[GRAVANDO] Arquivo criado em " + arquivo);
            System.out.println("[LENDO] Conteudo hexadecimal:");
            imprimirHex(arquivo);
        } catch (IOException excecao) {
            System.out.println(
                    "[ERRO] " + excecao.getClass().getSimpleName()
                    + " - " + excecao.getMessage()
            );
        }

        System.out.println("[RESULTADO] Produtos de exemplo:");

        for (Produto produto : produtosExemplo()) {
            System.out.println(produto);
        }
    }
}

/*
RESUMO PARA A PROVA
- - pasta() cria e retorna a pasta relativa dados/.
- - arquivo(nome) devolve um File dentro da pasta dados/.
- - produtosExemplo() retorna uma List<Produto> com tres produtos.
- - imprimirHex(File) le bytes com Files.readAllBytes().
- - Sao mostrados 16 bytes por linha com deslocamentos hexadecimais.
- - IOException deve ser tratada ao ler ou gravar arquivos.
*/
