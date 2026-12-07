package br.edu.pucminas.moeda.service;

import br.edu.pucminas.moeda.model.Aluno;
import br.edu.pucminas.moeda.model.EmpresaParceira;
import br.edu.pucminas.moeda.model.Resgate;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Emails do resgate: aluno e empresa parceira recebem o mesmo codigo do cupom, em texto e em QR Code. */
@Service
public class EmailResgateService {
    // Referenciado no template por <img src="cid:qrcode-cupom">
    private static final String CID_QR_CODE = "qrcode-cupom";
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final EnvioEmailService envioEmailService;
    private final QrCodeService qrCodeService;

    public EmailResgateService(EnvioEmailService envioEmailService, QrCodeService qrCodeService) {
        this.envioEmailService = envioEmailService;
        this.qrCodeService = qrCodeService;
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
        envioEmailService.enviarHtml(destinatario, assunto, template, context,
                new EnvioEmailService.ImagemInline(CID_QR_CODE, qrCodeService.gerarPng(codigoCupom)));
    }
}
