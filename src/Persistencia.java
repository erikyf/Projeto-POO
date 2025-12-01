
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.security.AnyTypePermission;
import java.io.File;
import java.io.FileInputStream;
import java.io.PrintWriter;

public class Persistencia {

    private XStream xstream = new XStream();

    public Persistencia() {
        
        xstream.addPermission(AnyTypePermission.ANY);
    }

    public void salvarCentral(CentralDeInformacoes central, String nomeArquivo) {
        try {
            String xml = xstream.toXML(central);
            PrintWriter writer = new PrintWriter(new File(nomeArquivo));
            writer.print(xml);
            writer.close();
        } catch (Exception e) {
            System.out.println("Erro ao salvar: " + e.getMessage());
        }
    }

    public CentralDeInformacoes recuperarCentral(String nomeArquivo) {
        File arquivo = new File(nomeArquivo);
        if (arquivo.exists()) {
            try {
                FileInputStream fis = new FileInputStream(arquivo);
                return (CentralDeInformacoes) xstream.fromXML(fis);
            } catch (Exception e) {
                System.out.println("Erro ao recuperar: " + e.getMessage());
            }
        }
        return new CentralDeInformacoes(); 
    }
}