package ProgramaMonitoria;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class SistemaMonitoria {
	private List<Usuario> usuarios;
    private List<Edital> editais;
    private Usuario usuarioLogado;
    private final String ARQUIVO_DADOS = "dados_monitoria.bin";
    private PersistenciaXML persistencia;

    public SistemaMonitoria() {
        this.usuarios = new ArrayList<>();
        this.editais = new ArrayList<>();
        this.persistencia = new PersistenciaXML(); 
        
        carregarDados(); 
    }

    public void cadastrarUsuario(Usuario u) {
        usuarios.add(u);
        salvarDados();
    }

    public Usuario fazerLogin(String email, String senha) throws MonitoriaException {
        for (Usuario u : usuarios) {
            if (u.autenticar(email, senha)) {
                this.usuarioLogado = u;
                return u;
            }
        }
        throw new MonitoriaException("Credenciais inválidas.");
    }

    public void cadastrarEdital(Edital e) {
        if (usuarioLogado instanceof Coordenador) { 
            editais.add(e);
            salvarDados();
        }
    }
    
    public List<Edital> getEditais() { return editais; }

    private void salvarDados() {
        persistencia.salvar(this.usuarios, this.editais);
    }

    private void carregarDados() {
        SistemaDadosWrapper dados = persistencia.carregar();
        
        if (dados != null) {
            this.usuarios = dados.getUsuarios();
            this.editais = dados.getEditais();
            System.out.println("Dados carregados via XML.");
        } else {
            System.out.println("Nenhum arquivo XML encontrado. Iniciando sistema vazio.");
        }
    }
    
    public boolean existeCoordenador() {
        for(Usuario u : usuarios) {
            if(u instanceof Coordenador) return true;
        }
        return false;
    }
}