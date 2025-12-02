package ProgramaMonitoria;

public class Aluno extends Usuario {
    private String matricula;

    public Aluno(String nome, String email, String senha, String matricula) {
        super(nome, email, senha);
        this.matricula = matricula;
    }
    
    public String getMatricula() { return matricula; }
}