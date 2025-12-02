package ProgramaMonitoria;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Inscricao implements Serializable, Comparable<Inscricao> {
    private Aluno aluno;
    private Disciplina disciplina;
    private double creAluno;
    private double notaDisciplina;
    private double pontuacaoFinal;

    public Inscricao(Aluno aluno, Disciplina disciplina, double creAluno, double notaDisciplina) {
        this.aluno = aluno;
        this.disciplina = disciplina;
        this.creAluno = creAluno;
        this.notaDisciplina = notaDisciplina;
    }

    // Lógica principal de cálculo 
    public void calcularPontuacao(double pesoCre, double pesoNota) {
        this.pontuacaoFinal = (this.creAluno * pesoCre) + (this.notaDisciplina * pesoNota);
    }

    // Implementação para ordenar as listas (Ranking) [cite: 39]
    @Override
    public int compareTo(Inscricao outra) {
        // Ordem decrescente (maior nota primeiro)
        return Double.compare(outra.pontuacaoFinal, this.pontuacaoFinal);
    }

    public double getPontuacaoFinal() { return pontuacaoFinal; }
    public Aluno getAluno() { return aluno; }
    public Disciplina getDisciplina() { return disciplina; }
}