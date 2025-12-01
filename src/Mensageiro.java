import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.*;

public class Mensageiro {
    public static void enviarEmail(String destinatario, String mensagemTexto) {
        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");

        Session session = Session.getInstance(props, new javax.mail.Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication("seu_email@gmail.com", "sua_senha_de_app");
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress("seu_email@gmail.com"));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destinatario));
            message.setSubject("Confirmação de Inscrição - Monitoria");
            message.setText(mensagemTexto);

            Transport.send(message);
            System.out.println("E-mail enviado com sucesso!");

        } catch (MessagingException e) {
            System.out.println("Erro ao enviar e-mail: " + e.getMessage());
        }
    }
}