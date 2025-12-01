import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Persistencia persistencia = new Persistencia();


        CentralDeInformacoes central = persistencia.recuperarCentral("central.xml");
        
        Scanner scanner = new Scanner(System.in);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy"); // Para ler datas
        
        String opcao = "";

        while (!opcao.equals("S")) {
            System.out.println("SISTEMA DE MONITORIA");
            System.out.println("1 - Novo Aluno");
            System.out.println("2 - Listar todos os alunos");
            System.out.println("3 - Exibir informações de um aluno");
            System.out.println("4 - Novo Edital");
            System.out.println("5 - Quantidade de editais cadastrados");
            System.out.println("6 - Detalhar um edital específico");
            System.out.println("7 - Inscrever aluno em vaga");
            System.out.println("8 - Gerar comprovante de inscrição (PDF)");
            System.out.println("S - Sair");
            System.out.print("\nDigite a opção desejada: ");
            
            opcao = scanner.nextLine().toUpperCase();

            switch (opcao) {
                case "1":
                    System.out.println("\nCADASTRO DE ALUNO");
                    System.out.print("Nome: ");
                    String nome = scanner.nextLine();
                    
                    System.out.print("Matrícula: ");
                    String matricula = scanner.nextLine();
                    
                    System.out.print("E-mail: ");
                    String email = scanner.nextLine();
                    
                    System.out.print("Senha: ");
                    String senha = scanner.nextLine();
                    
                    System.out.print("Sexo (M - Masculino / F - Feminino / O - Outro): ");
                    String sexoInput = scanner.nextLine().toUpperCase();
                    Sexo sexo = Sexo.OUTRO;
                    if(sexoInput.equals("M")) sexo = Sexo.MASCULINO;
                    else if(sexoInput.equals("F")) sexo = Sexo.FEMININO;
                    
                    Aluno novoAluno = new Aluno(nome, sexo, matricula, email, senha);
                    
                    if (central.adicionarAluno(novoAluno)) {
                        persistencia.salvarCentral(central, "central.xml"); 
                        System.out.println("Aluno cadastrado!");
                    } else {
                        System.out.println("Erro: Já existe um aluno com essa matrícula.");
                    }
                    break;

                case "2":
                    System.out.println("\nLISTA DE ALUNOS");
                    ArrayList<Aluno> lista = central.getTodosOsAlunos();
                    if (lista.isEmpty()) {
                        System.out.println("Nenhum aluno cadastrado.");
                    } else {
                        for (Aluno a : lista) {
                            System.out.println(a.toString()); 
                        }
                    }
                    break;

                case "3":
                    System.out.print("\nDigite a matrícula do aluno: ");
                    String matBusca = scanner.nextLine();
                    Aluno alunoEnc = central.recuperarAlunoPorMatricula(matBusca);
                    if (alunoEnc != null) {
                        System.out.println("Nome: " + alunoEnc.getNome());
                        System.out.println("Email: " + alunoEnc.getEmail());
                        System.out.println("Sexo: " + alunoEnc.getSexo());
                    } else {
                        System.out.println(">> Aluno não encontrado.");
                    }
                    break;

                case "4": 
                    System.out.println("\n--- NOVO EDITAL ---");
                    try {
                        System.out.print("Número do Edital (ex: 01/2025): ");
                        String numEdital = scanner.nextLine();
                        
                        System.out.print("Data de Início (dd/MM/yyyy): ");
                        LocalDate dataInicio = LocalDate.parse(scanner.nextLine(), formatter);
                        
                        System.out.print("Data de Fim (dd/MM/yyyy): ");
                        LocalDate dataFim = LocalDate.parse(scanner.nextLine(), formatter);
                        
                        Edital novoEdital = new Edital(numEdital, dataInicio, dataFim);
                        
                        String addDisc = "S";
                        while (addDisc.equalsIgnoreCase("S")) {
                            System.out.print("Nome da Disciplina: ");
                            String nomeDisc = scanner.nextLine();
                            System.out.print("Quantidade de Vagas: ");
                            int vagas = Integer.parseInt(scanner.nextLine());
                            
                            novoEdital.adicionarDisciplina(new Disciplina(nomeDisc, vagas));
                            
                            System.out.print("Adicionar outra disciplina? (S/N): ");
                            addDisc = scanner.nextLine();
                        }
                        
                        if (central.adicionarEdital(novoEdital)) {
                            persistencia.salvarCentral(central, "central.xml");
                            System.out.println(">> Sucesso: Edital cadastrado com ID: " + novoEdital.getId());
                        } else {
                            System.out.println(">> Erro ao salvar edital.");
                        }
                        
                    } catch (DateTimeParseException e) {
                        System.out.println(">> Erro: Formato de data inválido. Use dd/MM/yyyy.");
                    } catch (NumberFormatException e) {
                        System.out.println(">> Erro: Digite um número válido para as vagas.");
                    }
                    break;

                case "5":
                    System.out.println("\nTotal de editais cadastrados: " + central.getTodosOsEditais().size());
                    break;

                case "6":
                    System.out.print("\nDigite o ID do Edital (número longo): ");
                    try {
                        long idBusca = Long.parseLong(scanner.nextLine());
                        Edital editalEnc = central.recuperarEditalPeloId(idBusca);
                        if (editalEnc != null) {
                            System.out.println(editalEnc.toString()); 
                        } else {
                            System.out.println(">> Edital não encontrado.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println(">> Erro: O ID deve ser numérico.");
                    }
                    break;

                case "7": 
                    System.out.println("\n--- INSCRIÇÃO EM MONITORIA ---");
                    System.out.print("Matrícula do Aluno: ");
                    String matInsc = scanner.nextLine();
                    
                    System.out.print("ID do Edital: ");
                    try {
                        long idEditalInsc = Long.parseLong(scanner.nextLine());
                        System.out.print("Nome da Disciplina: ");
                        String discInsc = scanner.nextLine();
                        
                        Aluno a = central.recuperarAlunoPorMatricula(matInsc);
                        Edital e = central.recuperarEditalPeloId(idEditalInsc);
                        
                        if (a != null && e != null) {
                            boolean sucesso = e.inscrever(a, discInsc); 
                            
                            if (sucesso) {
                                System.out.println(">> Inscrição realizada com sucesso!");
                                persistencia.salvarCentral(central, "central.xml");
                                
                                System.out.println("Tentando enviar e-mail...");
                                Mensageiro.enviarEmail(a.getEmail(), 
                                    "Parabéns " + a.getNome() + ", sua inscrição na disciplina " + discInsc + " foi confirmada.");
                            } else {
                                System.out.println(">> Falha: Verifique se o edital está aberto, se a disciplina existe ou se há vagas.");
                            }
                        } else {
                            System.out.println(">> Erro: Aluno ou Edital não encontrados.");
                        }
                    } catch (NumberFormatException ex) {
                        System.out.println(">> Erro: ID inválido.");
                    }
                    break;

                case "8": 
                    System.out.println("\n--- GERAR COMPROVANTE PDF ---");
                    System.out.print("Matrícula do Aluno: ");
                    String matPdf = scanner.nextLine();
                    System.out.print("ID do Edital: ");
                    try {
                        long idPdf = Long.parseLong(scanner.nextLine());
                        GeradorDeRelatorios.obterComprovanteDeInscricoesAluno(matPdf, idPdf, central);
                        System.out.println(">> Verifique a pasta do projeto. Se houver inscrições, o PDF foi gerado.");
                    } catch (NumberFormatException ex) {
                        System.out.println(">> Erro: ID inválido.");
                    }
                    break;

                case "S":
                    System.out.println("Encerrando o sistema...");
                    break;

                default:
                    System.out.println(">> Opção inválida!");
            }
        }
        scanner.close();
    }
}