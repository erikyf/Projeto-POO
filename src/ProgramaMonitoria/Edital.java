package ProgramaMonitoria;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Edital implements Serializable {
    private long id; // Sugestão do documento [cite: 63]
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private double pesoCre;
    private double pesoNota;
    private List<Disciplina> disciplinas;
    private List<Inscricao> inscricoes;
    private boolean encerrado;

    public Edital(LocalDate dataInicio, LocalDate dataFim, double pesoCre, double pesoNota) throws MonitoriaException {
        if (pesoCre + pesoNota != 1.0) {
            throw new MonitoriaException("A soma dos pesos deve ser igual a 1.0"); // [cite: 23]
        }
        this.id = System.currentTimeMillis();
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
        this.pesoCre = pesoCre;
        this.pesoNota = pesoNota;
        this.disciplinas = new ArrayList<>();
        this.inscricoes = new ArrayList<>();
        this.encerrado = false;
    }

    public void adicionarDisciplina(Disciplina d) {
        this.disciplinas.add(d);
    }

    public void adicionarInscricao(Inscricao i) throws MonitoriaException {
        LocalDate hoje = LocalDate.now();
        if (hoje.isBefore(dataInicio) || hoje.isAfter(dataFim)) {
            throw new MonitoriaException("Fora do prazo de inscrição."); // 
        }
        this.inscricoes.add(i);
    }

    // Calcula resultado de todos os inscritos
    public void processarResultados() {
        for (Inscricao i : inscricoes) {
            i.calcularPontuacao(this.pesoCre, this.pesoNota);
        }
        // Ordena a lista geral baseada na nota (usando o compareTo da Inscricao)
        java.util.Collections.sort(inscricoes); 
    }

    public List<Disciplina> getDisciplinas() { return disciplinas; }
    public List<Inscricao> getInscricoes() { return inscricoes; }
    public long getId() { return id; }
    // Getters para datas, etc...
    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public LocalDate getDataFim() {
        return dataFim;
    }

    public boolean isEncerrado() {
        return encerrado;
    }

    public double getPesoCre() {
        return pesoCre;
    }

    public double getPesoNota() {
        return pesoNota;
    }
}

