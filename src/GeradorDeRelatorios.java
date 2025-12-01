import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import java.io.FileOutputStream;
import java.util.ArrayList;

public class GeradorDeRelatorios {

    public static void obterComprovanteDeInscricoesAluno(String matricula, long idEdital, CentralDeInformacoes central) {
        try {
            Document document = new Document();
            PdfWriter.getInstance(document, new FileOutputStream("relatorio_" + matricula + ".pdf"));
            document.open();

            document.add(new Paragraph("Comprovante de Inscrição"));
            document.add(new Paragraph("Matrícula: " + matricula));
            document.add(new Paragraph("Edital ID: " + idEdital));
            
            ArrayList<String> disc = central.recuperarInscricoesDeUmAlunoEmUmEdital(matricula, idEdital);
            for(String d : disc) { document.add(new Paragraph(d)); }

            document.close();
            System.out.println("PDF gerado com sucesso!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}