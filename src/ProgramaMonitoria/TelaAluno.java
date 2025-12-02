package ProgramaMonitoria;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;

public class TelaAluno extends JPanel {
    private SistemaMonitoria sistema;
    private Aluno alunoLogado;
    private MainApp mainApp;
    private JTable tabelaEditais;
    private DefaultTableModel modeloTabela;

    public TelaAluno(SistemaMonitoria sistema, Aluno aluno, MainApp mainApp) {
        this.sistema = sistema;
        this.alunoLogado = aluno;
        this.mainApp = mainApp;

        setLayout(new BorderLayout());

        // Header
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topPanel.add(new JLabel("Aluno: " + aluno.getNome() + " | Matrícula: " + aluno.getMatricula()));
        JButton btnLogout = new JButton("Sair");
        btnLogout.addActionListener(e -> mainApp.fazerLogout());
        topPanel.add(btnLogout);
        add(topPanel, BorderLayout.NORTH);

        // Tabela de Editais Disponíveis
        String[] colunas = {"ID", "Início", "Fim", "Disciplinas"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tabelaEditais = new JTable(modeloTabela);
        add(new JScrollPane(tabelaEditais), BorderLayout.CENTER);

        // Botão de Inscrição
        JButton btnInscrever = new JButton("Inscrever-se no Edital Selecionado");
        btnInscrever.addActionListener(e -> abrirInscricao());
        add(btnInscrever, BorderLayout.SOUTH);

        atualizarTabela();
    }

    private void atualizarTabela() {
        modeloTabela.setRowCount(0);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        for (Edital e : sistema.getEditais()) {
            modeloTabela.addRow(new Object[]{
                e.getId(),
                e.getDataInicio().format(dtf),
                e.getDataFim().format(dtf),
                e.getDisciplinas().size() + " disciplinas ofertadas"
            });
        }
    }

    // --- Lógica de Inscrição (Requisito 9) ---
    private void abrirInscricao() {
        int row = tabelaEditais.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um edital primeiro.");
            return;
        }
        Edital edital = sistema.getEditais().get(row);

        // 1. Escolher a disciplina
        // Converte a lista de disciplinas em um Array para o ComboBox
        Disciplina[] opcoes = edital.getDisciplinas().toArray(new Disciplina[0]);
        
        // Custom renderer para mostrar o nome da disciplina no ComboBox
        JComboBox<Disciplina> comboDisc = new JComboBox<>(opcoes);
        comboDisc.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if(value instanceof Disciplina){
                    setText(((Disciplina)value).getNome());
                }
                return this;
            }
        });

        // 2. Pedir dados (CRE e Nota)
        JPanel panel = new JPanel(new GridLayout(3, 2));
        JTextField txtCre = new JTextField();
        JTextField txtNota = new JTextField();

        panel.add(new JLabel("Disciplina:")); panel.add(comboDisc);
        panel.add(new JLabel("Seu CRE Atual:")); panel.add(txtCre);
        panel.add(new JLabel("Sua Média na Disciplina:")); panel.add(txtNota);

        int result = JOptionPane.showConfirmDialog(this, panel, "Inscrição", JOptionPane.OK_CANCEL_OPTION);
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                Disciplina disciplinaSelecionada = (Disciplina) comboDisc.getSelectedItem();
                double cre = Double.parseDouble(txtCre.getText());
                double nota = Double.parseDouble(txtNota.getText());

                Inscricao novaInscricao = new Inscricao(alunoLogado, disciplinaSelecionada, cre, nota);
                edital.adicionarInscricao(novaInscricao);
                
                JOptionPane.showMessageDialog(this, "Inscrição realizada com sucesso!");
                // Aqui você deve chamar sistema.salvarDados() se não for automático
                
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Digite apenas números válidos (use ponto para decimal).");
            } catch (MonitoriaException ex) {
                JOptionPane.showMessageDialog(this, "Erro: " + ex.getMessage());
            }
        }
    }
}