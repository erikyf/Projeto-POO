package ProgramaMonitoria;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class TelaCoordenador extends JPanel {
    private SistemaMonitoria sistema;
    private Coordenador coordenadorLogado;
    private MainApp mainApp;
    private JTable tabelaEditais;
    private DefaultTableModel modeloTabela;

    public TelaCoordenador(SistemaMonitoria sistema, Coordenador coord, MainApp mainApp) {
        this.sistema = sistema;
        this.coordenadorLogado = coord;
        this.mainApp = mainApp;

        setLayout(new BorderLayout());

        // --- Barra Superior (Boas Vindas + Logout) ---
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topPanel.add(new JLabel("Olá, Coordenador " + coord.getNome()));
        JButton btnLogout = new JButton("Sair");
        btnLogout.addActionListener(e -> mainApp.fazerLogout());
        topPanel.add(btnLogout);
        add(topPanel, BorderLayout.NORTH);

        // --- Centro (Lista de Editais) ---
        // Configuração da Tabela
        String[] colunas = {"ID", "Início", "Fim", "Disciplinas", "Status"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override // Impede edição direta na célula
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tabelaEditais = new JTable(modeloTabela);
        JScrollPane scrollPane = new JScrollPane(tabelaEditais);
        add(scrollPane, BorderLayout.CENTER);

        // --- Barra Inferior (Ações) ---
        JPanel bottomPanel = new JPanel();
        JButton btnNovo = new JButton("Novo Edital");
        JButton btnDetalhes = new JButton("Ver Detalhes / Resultados");
        
        btnNovo.addActionListener(e -> abrirDialogoNovoEdital());
        btnDetalhes.addActionListener(e -> verDetalhesEdital());
        
        bottomPanel.add(btnNovo);
        bottomPanel.add(btnDetalhes);
        add(bottomPanel, BorderLayout.SOUTH);

        atualizarTabela();
    }

    private void atualizarTabela() {
        modeloTabela.setRowCount(0); // Limpa tabela
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        
        for (Edital e : sistema.getEditais()) {
            Object[] linha = {
                e.getId(),
                e.getDataInicio().format(dtf),
                e.getDataFim().format(dtf),
                e.getDisciplinas().size(), // Qtd disciplinas
                "Aberto" // Simplificação. Idealmente verificar data
            };
            modeloTabela.addRow(linha);
        }
    }

    // --- Lógica de Criação de Edital (Requisito 4) ---
    private void abrirDialogoNovoEdital() {
        JDialog d = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Novo Edital", true);
        d.setLayout(new BorderLayout());
        d.setSize(500, 400);

        // Formulário básico
        JPanel formPanel = new JPanel(new GridLayout(4, 2));
        JTextField txtInicio = new JTextField("01/02/2025");
        JTextField txtFim = new JTextField("20/02/2025");
        JTextField txtPesoCre = new JTextField("0.7");
        JTextField txtPesoNota = new JTextField("0.3");

        formPanel.add(new JLabel("Início (dd/MM/yyyy):")); formPanel.add(txtInicio);
        formPanel.add(new JLabel("Fim (dd/MM/yyyy):")); formPanel.add(txtFim);
        formPanel.add(new JLabel("Peso CRE (0.0 - 1.0):")); formPanel.add(txtPesoCre);
        formPanel.add(new JLabel("Peso Nota (0.0 - 1.0):")); formPanel.add(txtPesoNota);

        // Lista de Disciplinas (Armazenadas temporariamente antes de salvar)
        List<Disciplina> disciplinasTemp = new ArrayList<>();
        DefaultListModel<String> listModel = new DefaultListModel<>();
        JList<String> listDisciplinas = new JList<>(listModel);
        
        JPanel discPanel = new JPanel(new BorderLayout());
        discPanel.setBorder(BorderFactory.createTitledBorder("Disciplinas do Edital"));
        discPanel.add(new JScrollPane(listDisciplinas), BorderLayout.CENTER);
        
        JButton btnAddDisc = new JButton("Adicionar Disciplina");
        btnAddDisc.addActionListener(ev -> {
            // Popup para criar disciplina
            JPanel p = new JPanel(new GridLayout(3, 2));
            JTextField tNome = new JTextField();
            JTextField tVagasR = new JTextField("1");
            JTextField tVagasV = new JTextField("0");
            p.add(new JLabel("Nome:")); p.add(tNome);
            p.add(new JLabel("Vagas Remuneradas:")); p.add(tVagasR);
            p.add(new JLabel("Vagas Voluntárias:")); p.add(tVagasV);
            
            int result = JOptionPane.showConfirmDialog(d, p, "Nova Disciplina", JOptionPane.OK_CANCEL_OPTION);
            if (result == JOptionPane.OK_OPTION) {
                try {
                    Disciplina disc = new Disciplina(tNome.getText(), 
                            Integer.parseInt(tVagasR.getText()), 
                            Integer.parseInt(tVagasV.getText()));
                    disciplinasTemp.add(disc);
                    listModel.addElement(disc.getNome() + " (R:" + disc.getVagasRemuneradas() + ", V:" + disc.getVagasVoluntarias() + ")");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(d, "Erro nos números.");
                }
            }
        });
        discPanel.add(btnAddDisc, BorderLayout.SOUTH);

        // Botão Salvar Edital
        JButton btnSalvar = new JButton("Publicar Edital");
        btnSalvar.addActionListener(ev -> {
            try {
                DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                LocalDate inicio = LocalDate.parse(txtInicio.getText(), dtf);
                LocalDate fim = LocalDate.parse(txtFim.getText(), dtf);
                double pCre = Double.parseDouble(txtPesoCre.getText());
                double pNota = Double.parseDouble(txtPesoNota.getText());

                Edital novoEdital = new Edital(inicio, fim, pCre, pNota);
                
                // Adiciona as disciplinas criadas ao edital
                for (Disciplina disc : disciplinasTemp) {
                    novoEdital.adicionarDisciplina(disc);
                }

                sistema.cadastrarEdital(novoEdital);
                JOptionPane.showMessageDialog(d, "Edital cadastrado!");
                atualizarTabela();
                d.dispose();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(d, "Erro: " + ex.getMessage());
            }
        });

        d.add(formPanel, BorderLayout.NORTH);
        d.add(discPanel, BorderLayout.CENTER);
        d.add(btnSalvar, BorderLayout.SOUTH);
        d.setVisible(true);
    }

    private void verDetalhesEdital() {
        int row = tabelaEditais.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um edital na tabela.");
            return;
        }
        
        // Recupera o edital selecionado
        Edital edital = sistema.getEditais().get(row);
        
        // Cria um diálogo para mostrar os inscritos
        JDialog d = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Gerenciar Inscritos", true);
        d.setSize(600, 400);
        d.setLayout(new BorderLayout());

        // Modelo da tabela de inscritos
        String[] colunas = {"Aluno", "Email", "Disciplina", "Pontuação"};
        DefaultTableModel modelInscritos = new DefaultTableModel(colunas, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        
        // Preenche a tabela com os dados reais
        // Se o edital ainda não foi processado, a pontuação será 0.0, mas os alunos aparecem
        for (Inscricao i : edital.getInscricoes()) {
            Object[] linha = {
                i.getAluno().getNome(),
                i.getAluno().getEmail(),
                i.getDisciplina().getNome(),
                String.format("%.2f", i.getPontuacaoFinal())
            };
            modelInscritos.addRow(linha);
        }
        
        JTable tableInscritos = new JTable(modelInscritos);
        d.add(new JScrollPane(tableInscritos), BorderLayout.CENTER);

        // --- Painel de Botões ---
        JPanel btnPanel = new JPanel();
        
        // Botão 1: Calcular Resultado (Já tínhamos esse conceito)
        JButton btnCalcular = new JButton("Calcular Resultados");
        btnCalcular.addActionListener(e -> {
            edital.processarResultados();
            d.dispose(); // Fecha para reabrir atualizado (ou poderia atualizar o model)
            verDetalhesEdital(); // Reabre atualizado
        });

        // Botão 2: Enviar E-mail (Requisito 8.3 e 14)
        JButton btnEmail = new JButton("Contatar Aluno");
        btnEmail.addActionListener(e -> {
            int selectedRow = tableInscritos.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(d, "Selecione um aluno na lista para enviar e-mail.");
                return;
            }

            // Pega o email da tabela (Coluna 1)
            String emailAluno = (String) modelInscritos.getValueAt(selectedRow, 1);
            String nomeAluno = (String) modelInscritos.getValueAt(selectedRow, 0);

            // Abre caixa para escrever a mensagem
            String mensagem = JOptionPane.showInputDialog(d, 
                    "Escreva a mensagem para " + nomeAluno + ":", 
                    "Enviar E-mail", JOptionPane.PLAIN_MESSAGE);

            if (mensagem != null && !mensagem.trim().isEmpty()) {
                try {
                    // Chama nossa classe de serviço
                    ServicoEmail.enviarEmail(emailAluno, "Comunicado Monitoria", mensagem);
                    JOptionPane.showMessageDialog(d, "E-mail enviado com sucesso!");
                } catch (Exception ex) {
                    ex.printStackTrace(); // Útil para ver erro no console da IDE
                    JOptionPane.showMessageDialog(d, "Erro ao enviar: " + ex.getMessage() + 
                            "\nVerifique se configurou a Senha de App corretamente.");
                }
            }
        });

        btnPanel.add(btnCalcular);
        btnPanel.add(btnEmail);
        d.add(btnPanel, BorderLayout.SOUTH);

        d.setLocationRelativeTo(this);
        d.setVisible(true);
    }
}