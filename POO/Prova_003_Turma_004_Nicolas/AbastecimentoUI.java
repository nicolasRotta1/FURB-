import java.io.File;
import java.io.IOException;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.awt.BorderLayout;    
import java.awt.FlowLayout;  

public class AbastecimentoUI extends JFrame {
        
        AbastecimentoArquivo arquivo = new AbastecimentoArquivo("Save_abastecimento.dat");

        private JTable tabela = new JTable();   

        private JTextField txtPosto= new JTextField(15);
        private JTextField txtLitros = new JTextField(6);
        private JTextField txtValorTotal = new JTextField(8);

            
        private JButton btnSalvar = new JButton("Salvar");
        private JButton btnCarregar = new JButton("Carregar");
        private JButton btnPrecoLitro = new JButton("Preço Litro");
        private JLabel lblMensagem = new JLabel("Mensagem");
        private JLabel lblvalorTotal = new JLabel("Valor Total");

        public AbastecimentoUI(){
            setLayout(new BorderLayout(10, 10));

            JPanel painelesquerda = new JPanel(new FlowLayout());

            painelesquerda.add(new JLabel("Posto:"));
            painelesquerda.add(txtPosto);
            painelesquerda.add(new JLabel("Litros:"));
            painelesquerda.add(txtLitros);
            painelesquerda.add(new JLabel(""));
            painelesquerda.add(txtValorTotal);

            add(painelesquerda, BorderLayout.WEST);


            JPanel painelBtn = new JPanel(new FlowLayout());
            painelBtn.add(btnSalvar);
            painelBtn.add(btnCarregar);
            painelBtn.add(btnPrecoLitro);


            JPanel painelSul = new JPanel(new FlowLayout());

            painelSul.add(painelBtn);
            painelSul.add(lblvalorTotal);
            add(painelSul, BorderLayout.SOUTH);

            btnSalvar.addActionListener(e -> salvar());
            btnCarregar.addActionListener(e -> carregar());
            btnPrecoLitro.addActionListener(e -> calcularPrecoLitro());

            

            setDefaultCloseOperation(EXIT_ON_CLOSE);
            setLocationRelativeTo(null);
            setSize(500, 300);
            setVisible(true);


            

            
        }
    
        private void salvar() {
            String posto = txtPosto.getText().trim();
            double Litros = Double.parseDouble(txtLitros.getText());
            double valorTotal = Double.parseDouble(txtValorTotal.getText());
            try{ 
                arquivo.salvar(new Abastecimento(posto, Litros, valorTotal));
                JOptionPane.showMessageDialog(lblMensagem ,"Abastecimento salvo!");
            }catch(IOException | IllegalArgumentException e ){
                JOptionPane.showMessageDialog(lblMensagem , e.getMessage());
            }
       
        }

        private void carregar(){
            try{
                Abastecimento abastecimento = arquivo.carregar();
                txtPosto.setText(abastecimento.getPosto());
                txtLitros.setText(String.valueOf(abastecimento.getLitros()));
                txtValorTotal.setText(String.valueOf(abastecimento.getValorTotal()));

                JOptionPane.showMessageDialog(lblMensagem ,"Abastecimento Carregado");
            }catch(IOException e){
                lblMensagem.setText(e.getMessage());
            }
        }

        private void calcularPrecoLitro(){
            Abastecimento abastecimento = new Abastecimento(txtPosto.getText(), Double.parseDouble(txtLitros.getText()), Double.parseDouble(txtValorTotal.getText()));
            
            lblvalorTotal.setText(String.valueOf("Preço por litro: R$"+ abastecimento.calcularPrecoLitro()));
            
        }
    
    public static void main(String[] args) {
        new AbastecimentoUI();
    }
}


