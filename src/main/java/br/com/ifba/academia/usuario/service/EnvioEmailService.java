package br.com.ifba.academia.usuario.service;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EnvioEmailService {
    private final JavaMailSender remetenteEmail;
    private final String emailRemetente;

    public EnvioEmailService(JavaMailSender remetenteEmail,
            @Value("${aerogym.email.from:${spring.mail.username}}") String emailRemetente) {
        this.remetenteEmail = remetenteEmail;
        this.emailRemetente = emailRemetente;
    }

    public void enviarCodigoRecuperacao(String destinatario, String codigo, Duration validade) {
        MimeMessage mensagem = remetenteEmail.createMimeMessage();
        try {
            MimeMessageHelper helper = new MimeMessageHelper(mensagem, false, StandardCharsets.UTF_8.name());
            helper.setFrom(emailRemetente);
            helper.setTo(destinatario);
            helper.setSubject("Código para recuperar sua senha do AeroGym");
            helper.setText("Olá!\n\n"
                    + "Recebemos uma solicitação para redefinir a senha da sua conta AeroGym.\n"
                    + "Seu código de verificação é: " + codigo + "\n\n"
                    + "O código expira em " + validade.toMinutes() + " minutos e só pode ser usado uma vez.\n"
                    + "Se você não solicitou a recuperação, ignore esta mensagem.", false);
        } catch (MessagingException excecao) {
            throw new org.springframework.mail.MailPreparationException(
                    "Não foi possível preparar o e-mail de recuperação.", excecao);
        }
        remetenteEmail.send(mensagem);
    }
}
