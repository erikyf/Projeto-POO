import java.util.ArrayList;

public class CentralDeInformacoes {
    private ArrayList<Aluno> todosOsAlunos = new ArrayList<>();
    private ArrayList<Edital> todosOsEditais = new ArrayList<>();

    public boolean adicionarAluno(Aluno aluno) {
        if (recuperarAlunoPorMatricula(aluno.getMatricula()) != null) {
            return false;
        }
        todosOsAlunos.add(aluno);
        return true;
    }

    public Aluno recuperarAlunoPorMatricula(String matricula) {
        for (Aluno a : todosOsAlunos) {
            if (a.getMatricula().equals(matricula)) {
                return a;
            }
        }
        return null; 
    }
    
    public boolean adicionarEdital(Edital edital) {
        if (recuperarEditalPeloId(edital.getId()) != null) {
            return false;
        }
        todosOsEditais.add(edital);
        return true;
    }

    public Edital recuperarEditalPeloId(long id) {
        for (Edital e : todosOsEditais) {
            if (e.getId() == id) {
                return e;
            }
        }
        return null;
    }
    
    public ArrayList<String> recuperarInscricoesDeUmAlunoEmUmEdital(String matricula, long idEdital) {
        Edital edital = recuperarEditalPeloId(idEdital);
        Aluno aluno = recuperarAlunoPorMatricula(matricula);
        
        if (edital == null || aluno == null) return null;

        ArrayList<String> vagasDoAluno = new ArrayList<>();
        return vagasDoAluno;
    }

    public ArrayList<Aluno> getTodosOsAlunos() { return todosOsAlunos; }
    public void setTodosOsAlunos(ArrayList<Aluno> todosOsAlunos) { this.todosOsAlunos = todosOsAlunos; }
    public ArrayList<Edital> getTodosOsEditais() { return todosOsEditais; }
}