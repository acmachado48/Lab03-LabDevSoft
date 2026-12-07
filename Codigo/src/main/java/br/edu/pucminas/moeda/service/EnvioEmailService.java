package br.edu.pucminas.moeda.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.nio.charset.StandardCharsets;

/**
 * Monta e envia os emails HTML do sistema a partir de templates Thymeleaf.
 * Uma falha no SMTP (servidor fora do ar, senha errada ou porta bloqueada, como no plano
 * gratuito do Render) e apenas registrada no log: a operacao de negocio ja foi gravada.
 */
@Service
public class EnvioEmailService {
    private static final Logger log = LoggerFactory.getLogger(EnvioEmailService.class);

    /** Imagem embutida no corpo do email, referenciada no template por cid:<contentId>. */
    public record ImagemInline(String contentId, byte[] png) {}

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final String remetente;

    public EnvioEmailService(JavaMailSender mailSender, TemplateEngine templateEngine,
                             @Value("${app.mail.from}") String remetente) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
        this.remetente = remetente;
    }

    public void enviarHtml(String destinatario, String assunto, String template,
                           Context context, ImagemInline imagem) {
        try {
            MimeMessage mensagem = mailSender.createMimeMessage();
            // multipart apenas quando ha imagem embutida
            MimeMessageHelper helper = new MimeMessageHelper(mensagem, imagem != null, StandardCharsets.UTF_8.name());
            helper.setFrom(remetente);
            helper.setTo(destinatario);
            helper.setSubject(assunto);
            helper.setText(templateEngine.process(template, context), true);
            if (imagem != null) {
                helper.addInline(imagem.contentId(), new ByteArrayResource(imagem.png()), "image/png");
            }
            mailSender.send(mensagem);
        } catch (MessagingException | RuntimeException exception) {
            log.warn("Nao foi possivel enviar o email \"{}\" para {}: {}",
                    assunto, destinatario, exception.getMessage());
        }
    }
}
