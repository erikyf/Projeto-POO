import java.util.ArrayList;

public class Disciplina {
	private String nome;
	private int vagas;
	private ArrayList<Aluno> inscritos;
	
	public Disciplina(String nome, int vagas) {
		this.nome = nome;
		this.vagas = vagas;
		this.inscritos = new ArrayList<>();
	}

	public String getNome() {
		return nome;
	}

	public int getVagas() {
		return vagas;
	}

	public ArrayList<Aluno> getInscritos() {
		return inscritos;
	}
	
	public boolean adicionarInscrito(Aluno aluno) {
        if (inscritos.size() < vagas) {
            inscritos.add(aluno);
            return true;
        }
        return false;
    }
	

}
