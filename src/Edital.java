import java.time.LocalDate;
import java.util.ArrayList;

public class Edital {
    private long id;
    private String numero;
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private ArrayList<Disciplina> disciplinas;

    public Edital() {
        this.id = System.currentTimeMillis();
        this.disciplinas = new ArrayList<>();
    }

    public Edital(String numero, LocalDate dataInicio, LocalDate dataFim) {
        this.id = System.currentTimeMillis();
        this.numero = numero;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
        this.disciplinas = new ArrayList<>();
    }
    
    public void adicionarDisciplina(Disciplina d) {
        this.disciplinas.add(d);
    }

    public boolean jaAcabou() {
        return LocalDate.now().isAfter(dataFim);
    }

    public boolean inscrever(Aluno aluno, String nomeDisciplina) {
        LocalDate hoje = LocalDate.now();
        
        if (hoje.isBefore(dataInicio) || hoje.isAfter(dataFim)) {
            return false;
        }

        for (Disciplina d : disciplinas) {
            if (d.getNome().equalsIgnoreCase(nomeDisciplina)) {
                return d.adicionarInscrito(aluno);
            }
        }
        return false;
    }

    public long getId() { return id; }
    public String getNumero() { return numero; }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Edital de Monitoria ").append(numero).append(" - \n");
        sb.append("#Disciplinas \n");
        for (Disciplina d : disciplinas) {
            sb.append(d.getNome()).append(" - ").append(d.getVagas()).append(" vagas \n");
        }
        String status = jaAcabou() ? "encerradas" : "abertas";
        sb.append("Inscrições ").append(status).append(".");
        return sb.toString();
    }
}