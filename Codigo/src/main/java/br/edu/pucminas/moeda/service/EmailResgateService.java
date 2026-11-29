package br.edu.pucminas.moeda.service;

import br.edu.pucminas.moeda.model.Aluno;
import br.edu.pucminas.moeda.model.EmpresaParceira;
import br.edu.pucminas.moeda.model.Resgate;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.MailPreparationException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Emails do resgate: aluno e empresa parceira recebem o mesmo codigo do cupom, em texto e em QR Code. */
@Service
public class EmailResgateService {
    // Referenciado no template por <img src="cid:qrcode-cupom">
    private static final String CID_QR_CODE = "qrcode-cupom";
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final QrCodeService qrCodeService;
    private final String remetente;

    public EmailResgateService(JavaMailSender mailSender, TemplateEngine templateEngine,
                               QrCodeService qrCodeService, @Value("${app.mail.from}") String remetente) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
        this.qrCodeService = qrCodeService;
        this.remetente = remetente;
    }

    public void enviarCupomAoAluno(Aluno aluno, Resgate resgate) {
        Context context = criarContexto(resgate);
        context.setVariable("nomeDestinatario", aluno.getNome());

        enviar(aluno.getEmail(), "Seu cupom de resgate: " + resgate.getCodigoCupom(),
                "email/cupom-resgate-aluno", context, resgate.getCodigoCupom());
    }

    public void notificarEmpresa(EmpresaParceira empresa, Aluno aluno, Resgate resgate) {
        Context context = criarContexto(resgate);
        context.setVariable("nomeDestinatario", empresa.getNome());
        context.setVariable("nomeAluno", aluno.getNome());

        enviar(empresa.getEmail(), "Nova vantagem resgatada: cupom " + resgate.getCodigoCupom(),
                "email/cupom-resgate-empresa", context, resgate.getCodigoCupom());
    }

    private Context criarContexto(Resgate resgate) {
        Context context = new Context(Locale.forLanguageTag("pt-BR"));
        context.setVariable("codigoCupom", resgate.getCodigoCupom());
        context.setVariable("descricaoVantagem", resgate.getVantagem().getDescricao());
        context.setVariable("nomeEmpresa", resgate.getVantagem().getEmpresa().getNome());
        context.setVariable("valor", resgate.getValor());
        context.setVariable("dataResgate", resgate.getDataResgate().format(FORMATO_DATA));
        return context;
    }

    private void enviar(String destinatario, String assunto, String template, Context context, String codigoCupom) {
        MimeMessage mensagem = mailSender.createMimeMessage();
        try {
            // multipart = true para embutir a imagem do QR Code no corpo do email
            MimeMessageHelper helper = new MimeMessageHelper(mensagem, true, StandardCharsets.UTF_8.name());
            helper.setFrom(remetente);
            helper.setTo(destinatario);
            helper.setSubject(assunto);
            helper.setText(templateEngine.process(template, context), true);
            helper.addInline(CID_QR_CODE, new ByteArrayResource(qrCodeService.gerarPng(codigoCupom)), "image/png");
        } catch (MessagingException exception) {
            throw new MailPreparationException(
                    "Não foi possível preparar o email do cupom para " + destinatario, exception);
        }
        mailSender.send(mensagem);
    }
}
