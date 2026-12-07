package br.edu.pucminas.moeda.service;

import br.edu.pucminas.moeda.model.Aluno;
import br.edu.pucminas.moeda.model.EmpresaParceira;
import br.edu.pucminas.moeda.model.Resgate;
import br.edu.pucminas.moeda.model.Vantagem;
import jakarta.mail.BodyPart;
import jakarta.mail.Multipart;
import jakarta.mail.Part;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EmailResgateServiceTests {

    /** Guarda as mensagens em vez de enviar por SMTP. */
    private static class MailSenderFalso extends JavaMailSenderImpl {
        final List<MimeMessage> enviadas = new ArrayList<>();

        @Override
        public void send(MimeMessage mensagem) {
            enviadas.add(mensagem);
        }
    }

    @Test
    void emailsDoAlunoEDaEmpresaTrazemOCodigoEOQrCodeEmbutido() throws Exception {
        MailSenderFalso mailSender = new MailSenderFalso();
        EnvioEmailService envioEmailService = new EnvioEmailService(
                mailSender, criarTemplateEngine(), "sistema@moeda.test");
        EmailResgateService service = new EmailResgateService(envioEmailService, new QrCodeService());
        Resgate resgate = criarResgate();

        service.enviarCupomAoAluno(resgate.getAluno(), resgate);
        service.notificarEmpresa(resgate.getVantagem().getEmpresa(), resgate.getAluno(), resgate);

        assertEquals(2, mailSender.enviadas.size());
        for (MimeMessage mensagem : mailSender.enviadas) {
            mensagem.saveChanges();
            String html = encontrarHtml(mensagem);
            assertTrue(html.contains(resgate.getCodigoCupom()));
            assertTrue(html.contains("cid:qrcode-cupom"));
            assertTrue(temImagemInline(mensagem, "<qrcode-cupom>"));
        }
    }

    private Resgate criarResgate() {
        EmpresaParceira empresa = new EmpresaParceira();
        empresa.setNome("Livraria Teste");
        empresa.setEmail("empresa@moeda.test");
        Vantagem vantagem = new Vantagem();
        vantagem.setDescricao("Desconto de 10%");
        vantagem.setEmpresa(empresa);
        Aluno aluno = new Aluno();
        aluno.setNome("Aluno Teste");
        aluno.setEmail("aluno@moeda.test");
        Resgate resgate = new Resgate();
        resgate.setAluno(aluno);
        resgate.setVantagem(vantagem);
        resgate.setValor(50);
        return resgate;
    }

    private TemplateEngine criarTemplateEngine() {
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setCharacterEncoding("UTF-8");
        SpringTemplateEngine engine = new SpringTemplateEngine();
        engine.setTemplateResolver(resolver);
        return engine;
    }

    private String encontrarHtml(Part parte) throws Exception {
        if (parte.isMimeType("text/html")) {
            return (String) parte.getContent();
        }
        if (parte.getContent() instanceof Multipart multipart) {
            for (int i = 0; i < multipart.getCount(); i++) {
                String html = encontrarHtml(multipart.getBodyPart(i));
                if (html != null) return html;
            }
        }
        return null;
    }

    private boolean temImagemInline(Part parte, String contentId) throws Exception {
        if (parte instanceof BodyPart corpo && parte.isMimeType("image/png")
                && contentId.equals(corpo.getHeader("Content-ID")[0])) {
            return true;
        }
        if (parte.getContent() instanceof Multipart multipart) {
            for (int i = 0; i < multipart.getCount(); i++) {
                if (temImagemInline(multipart.getBodyPart(i), contentId)) return true;
            }
        }
        return false;
    }
}
