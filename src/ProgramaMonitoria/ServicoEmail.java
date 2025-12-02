package ProgramaMonitoria;

import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.*;

public class ServicoEmail {
    // Configurações do servidor (Exemplo com Gmail)
    private static final String HOST = "smtp.gmail.com";
    private static final String PORTA = "587";
    private static final String USUARIO = "seu_email@gmail.com"; // Coloque seu e-mail aqui
    private static final String SENHA = "sua_senha_de_app"; // Coloque sua Senha de App aqui

    public static void enviarEmail(String destinatario, String assunto, String mensagemTexto) throws Exception {
        // 1. Configuração das propriedades do servidor SMTP
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", HOST);
        props.put("mail.smtp.port", PORTA);
        props.put("mail.smtp.ssl.trust", HOST);

        // 2. Criação da sessão com autenticação
        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(USUARIO, SENHA);
            }
        });

        // 3. Montagem da mensagem
        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(USUARIO));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destinatario));
        message.setSubject(assunto);
        message.setText(mensagemTexto);

        // 4. Envio
        Transport.send(message);
        System.out.println("E-mail enviado com sucesso para: " + destinatario);
    }
}