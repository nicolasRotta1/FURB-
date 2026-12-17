import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;

public class AbastecimentoArquivo {
    private String nomeArquivo;

    public AbastecimentoArquivo(String nomeArquivo) {
        this.nomeArquivo = nomeArquivo;
    }

    public void salvar(Abastecimento abastecimento) throws IOException{
        File save_abastecimento = new File(nomeArquivo);
         try (DataOutputStream out = new DataOutputStream(new FileOutputStream(save_abastecimento))){
            out.writeUTF(abastecimento.getPosto());
            out.writeDouble(abastecimento.getLitros());
            out.writeDouble(abastecimento.getValorTotal());
         }

    }

    public Abastecimento carregar() throws IOException{
        File file = new File(nomeArquivo);

        try (DataInputStream in = new DataInputStream(new FileInputStream(file))){
            String posto = in.readUTF();
            double litros = in.readDouble();
            double valorTotal = in.readDouble();
            return new Abastecimento(posto, litros, valorTotal);
        }
        
    }
}
