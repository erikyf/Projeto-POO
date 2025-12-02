package ProgramaMonitoria;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

// Arquivo: SistemaMonitoria.java
public class SistemaMonitoria {
    private List<Usuario> usuarios;
    private List<Edital> editais;
    private Usuario usuarioLogado;
    private final String ARQUIVO_DADOS = "dados_monitoria.bin";

    public SistemaMonitoria() {
        this.usuarios = new ArrayList<>();
        this.editais = new ArrayList<>();
        carregarDados(); // Tenta carregar dados ao iniciar
    }

    // Cadastro de usuário [cite: 17, 12]
    public void cadastrarUsuario(Usuario u) {
        usuarios.add(u);
        salvarDados();
    }

    // Login [cite: 13, 14]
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
        if (usuarioLogado instanceof Coordenador) { // Apenas coordenador [cite: 18]
            editais.add(e);
            salvarDados();
        }
    }
    
    public List<Edital> getEditais() { return editais; }

    // --- Persistência (Salvar em Arquivo) [cite: 72] ---
    private void salvarDados() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ARQUIVO_DADOS))) {
            oos.writeObject(usuarios);
            oos.writeObject(editais);
        } catch (IOException e) {
            System.err.println("Erro ao salvar dados: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void carregarDados() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(ARQUIVO_DADOS))) {
            this.usuarios = (List<Usuario>) ois.readObject();
            this.editais = (List<Edital>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            // Arquivo não existe ou vazio, inicia listas vazias
            System.out.println("Iniciando banco de dados novo.");
        }
    }
    
    // Verifica se precisa criar o primeiro coordenador [cite: 10]
    public boolean existeCoordenador() {
        for(Usuario u : usuarios) {
            if(u instanceof Coordenador) return true;
        }
        return false;
    }
}