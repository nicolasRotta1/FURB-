package persistencia;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.nio.file.Files;
import java.util.Date;
import java.util.Locale;

/**
 * Demonstra operacoes da API File que acessam o sistema de arquivos,
 * mas nao leem nem escrevem o conteudo dos arquivos.
 */
public class ExemploFile {
    private static File pastaExemplo;
    private static File arquivoTemporario;

    public static void main(String[] args) {
        try {
            pastaExemplo = Files.createTempDirectory(
                    Dados.pasta().toPath(),
                    "exemplo-file-"
            ).toFile();
        } catch (IOException excecao) {
            System.out.println(
                    "[ERRO] " + excecao.getClass().getSimpleName()
                    + " - " + excecao.getMessage()
            );
            return;
        }

        secao1NaoCriaArquivo();
        secao2Caminhos();
        secao3Diretorios();
        secao4CriarArquivo();
        secao5ListarDiretorio();
        secao6RenomearExcluir();
        secao7ArquivoTemporario();
        secao8Propriedades();
        limparArquivosCriados();
    }

    private static void secao1NaoCriaArquivo() {
        System.out.println("\n[1 - File nao cria nada]");

        File inexistente = arquivoDemo("arquivo-inexistente.dat");

        System.out.println("[RESULTADO] existe = " + inexistente.exists());
        System.out.println("[RESULTADO] isFile = " + inexistente.isFile());
        System.out.println("[RESULTADO] isDirectory = " + inexistente.isDirectory());
        System.out.println(
                "[EXPLICACAO] Um objeto File representa apenas um caminho;"
                + " construi-lo nao cria o arquivo no disco."
        );
    }

    private static void secao2Caminhos() {
        System.out.println("\n[2 - Caminhos absolutos e relativos]");

        File relativo = arquivoDemo("produto.dat");

        System.out.println("[RESULTADO] getPath = " + relativo.getPath());
        System.out.println("[RESULTADO] getAbsolutePath = " + relativo.getAbsolutePath());
        System.out.println("[RESULTADO] isAbsolute = " + relativo.isAbsolute());
        System.out.println("[RESULTADO] getName = " + relativo.getName());
        System.out.println("[RESULTADO] getParent = " + relativo.getParent());

        System.out.println("[RESULTADO] File.separator = " + File.separator);
        System.out.println(
                "[EXPLICACAO] Em Java, \"D:\\\\dados.dat\" representa D:\\dados.dat:"
                + " a barra invertida precisa ser duplicada na String."
        );
        System.out.println(
                "[EXPLICACAO] \"dados/dados.dat\" e compativel com Windows,"
                + " Linux e macOS, pois \"/\" funciona em todas as plataformas."
        );
        System.out.println(
                "[EXPLICACAO] O caminho relativo abaixo nao inclui a unidade"
                + " ou o diretorio inicial completo."
        );
    }

    private static void secao3Diretorios() {
        System.out.println("\n[3 - mkdir() x mkdirs()]");

        File paiSemCriar = arquivoDemo("pai-nao-existente");
        File filhoComMkdir = new File(paiSemCriar, "filho");

        boolean resultadoMkdir =
                filhoComMkdir.mkdir();

        System.out.println(
                "[RESULTADO] mkdir() sem pai existente = "
                + resultadoMkdir
        );

        File paiComMkdirs = arquivoDemo("estrutura-mkdirs");
        File filhoComMkdirs = new File(paiComMkdirs, "filho");

        boolean resultadoMkdirs =
                filhoComMkdirs.mkdirs();

        System.out.println(
                "[RESULTADO] mkdirs() com pais inexistentes = "
                + resultadoMkdirs
        );
        System.out.println(
                "[EXPLICACAO] mkdir() cria apenas o ultimo diretorio;"
                + " mkdirs() cria todos os pais necessarios."
        );
    }

    private static void secao4CriarArquivo() {
        System.out.println("\n[4 - createNewFile()]");

        File vazio = arquivoDemo("arquivo-vazio.txt");

        try {
            boolean criadoPrimeiraVez = vazio.createNewFile();
            System.out.println(
                    "[RESULTADO] primeira createNewFile() = "
                    + criadoPrimeiraVez
            );

            boolean criadoNovamente = vazio.createNewFile();
            System.out.println(
                    "[RESULTADO] segunda createNewFile() = "
                    + criadoNovamente
            );
            System.out.println(
                    "[RESULTADO] length() = "
                    + vazio.length()
                    + " bytes"
            );
        } catch (IOException excecao) {
            System.out.println(
                    "[ERRO] " + excecao.getClass().getSimpleName()
                    + " - " + excecao.getMessage()
            );
        }
    }

    private static void secao5ListarDiretorio() {
        System.out.println("\n[5 - listFiles()]");

        File pastaLista = arquivoDemo("lista-arquivos");
        if (pastaLista.mkdirs()) {
            System.out.println("[CRIANDO] Pasta " + pastaLista);
        }

        File subpasta = new File(pastaLista, "subpasta");
        subpasta.mkdirs();

        criarArquivoVazio(new File(pastaLista, "produto.txt"));
        criarArquivoVazio(new File(pastaLista, "estoque.bin"));
        criarArquivoVazio(new File(pastaLista, "leitura.dat"));

        File[] itens = pastaLista.listFiles();

        if (itens == null) {
            System.out.println("[RESULTADO] A pasta nao pode ser listada.");
            return;
        }

        for (File item : itens) {
            if (item.isDirectory()) {
                System.out.println(
                        "[LENDO] DIRETORIO - " + item.getName()
                        + " - 0 bytes"
                );
            } else if (item.isFile()) {
                System.out.println(
                        "[LENDO] ARQUIVO - " + item.getName()
                        + " - " + item.length() + " bytes"
                );
            }
        }
    }

    private static void criarArquivoVazio(File arquivo) {
        try {
            arquivo.createNewFile();
        } catch (IOException excecao) {
            System.out.println(
                    "[ERRO] " + excecao.getClass().getSimpleName()
                    + " - " + excecao.getMessage()
            );
        }
    }

    private static void secao6RenomearExcluir() {
        System.out.println("\n[6 - renameTo() e delete()]");

        File origem = arquivoDemo("renomear.txt");
        File destino = arquivoDemo("renomeado.txt");

        criarArquivoVazio(origem);

        boolean renomeado =
                origem.renameTo(destino);

        System.out.println(
                "[RESULTADO] renameTo() = "
                + renomeado
        );

        boolean arquivoExcluido =
                destino.delete();

        System.out.println(
                "[RESULTADO] delete() no arquivo = "
                + arquivoExcluido
        );

        File pastaNaoVazia =
                arquivoDemo("pasta-nao-vazia");
        pastaNaoVazia.mkdirs();
        criarArquivoVazio(new File(pastaNaoVazia, "conteudo.txt"));

        boolean pastaExcluidaComConteudo =
                pastaNaoVazia.delete();

        System.out.println(
                "[RESULTADO] delete() em pasta nao vazia = "
                + pastaExcluidaComConteudo
        );

        File conteudo = new File(pastaNaoVazia, "conteudo.txt");
        conteudo.delete();

        boolean pastaExcluidaVazia =
                pastaNaoVazia.delete();

        System.out.println(
                "[RESULTADO] delete() apos remover o conteudo = "
                + pastaExcluidaVazia
        );
        System.out.println(
                "[EXPLICACAO] Primeiro exclua os arquivos internos;"
                + " depois exclua o diretorio."
        );
    }

    private static void secao7ArquivoTemporario() {
        System.out.println("\n[7 - createTempFile()]");

        try {
            File temporario =
                    File.createTempFile("exemplo-java-", ".tmp");
            arquivoTemporario = temporario;

            System.out.println(
                    "[RESULTADO] Arquivo temporario criado em "
                    + temporario.getAbsolutePath()
            );
            System.out.println(
                    "[RESULTADO] prefixo = exemplo-java-;"
                    + " suffix = .tmp"
            );

            temporario.deleteOnExit();
        } catch (IOException excecao) {
            System.out.println(
                    "[ERRO] " + excecao.getClass().getSimpleName()
                    + " - " + excecao.getMessage()
            );
        }
    }

    private static void secao8Propriedades() {
        System.out.println("\n[8 - Outras propriedades]");

        File arquivo = arquivoDemo("arquivo-vazio.txt");

        System.out.println("[RESULTADO] canRead = " + arquivo.canRead());
        System.out.println("[RESULTADO] canWrite = " + arquivo.canWrite());

        SimpleDateFormat formato =
                new SimpleDateFormat(
                        "dd/MM/yyyy HH:mm:ss",
                        Locale.forLanguageTag("pt-BR")
                );
        String dataModificacao =
                formato.format(new Date(arquivo.lastModified()));

        System.out.println(
                "[RESULTADO] lastModified = "
                + dataModificacao
        );
        System.out.println("[RESULTADO] isHidden = " + arquivo.isHidden());

        long espacoLivreMB =
                arquivo.getFreeSpace() / (1024L * 1024L);

        System.out.println(
                "[RESULTADO] getFreeSpace = "
                + espacoLivreMB
                + " MB"
        );
    }

    private static void limparArquivosCriados() {
        System.out.println("\n[LIMPEZA]");

        boolean pastaRemovida =
                excluirRecursivamente(pastaExemplo);
        boolean temporarioRemovido =
                arquivoTemporario == null
                || !arquivoTemporario.exists()
                || arquivoTemporario.delete();

        System.out.println(
                pastaRemovida && temporarioRemovido
                        ? "[RESULTADO] Arquivos e diretorios criados foram removidos."
                        : "[ERRO] Nao foi possivel remover todos os arquivos do exemplo."
        );
    }

    private static File arquivoDemo(String nome) {
        return new File(pastaExemplo, nome);
    }

    private static boolean excluirRecursivamente(File arquivo) {
        if (arquivo.isDirectory()) {
            File[] itens =
                    arquivo.listFiles();

            if (itens == null) {
                return false;
            }

            for (File item : itens) {
                if (!excluirRecursivamente(item)) {
                    return false;
                }
            }
        }

        return arquivo.delete();
    }
}

/*
RESUMO PARA A PROVA
- - new File() representa um caminho e nao cria o arquivo automaticamente.
- - createNewFile() cria um arquivo vazio; mkdir() cria um pai unico e mkdirs() cria todos.
- - exists(), isFile(), isDirectory(), length(), listFiles() e renameTo() consultam ou alteram nomes no sistema.
- - delete() remove arquivo ou diretorio vazio; remover o diretorio nao-vazio exige remover os itens antes.
- - createTempFile() cria um arquivo temporario; deleteOnExit() agenda sua remocao ao encerrar o programa.
- - File acessa metadados e o sistema de arquivos, mas nao le nem grava o conteudo.

COMPARACAO FINAL
+-------------------------+-------------------------------------------+
| File                    | Streams                                   |
+-------------------------+-------------------------------------------+
| Acessa nomes/caminhos   | Acessam o conteudo dos dados              |
| Cria/remove/lista       | Leem/gravam bytes ou caracteres           |
| Consulta metadados      | Precisam de abertura e fluxo              |
| Nao altera o conteudo   | Transferem dados entre origem e destino   |
+-------------------------+-------------------------------------------+
*/
