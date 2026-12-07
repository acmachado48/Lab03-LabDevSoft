package br.edu.pucminas.moeda.service;

import br.edu.pucminas.moeda.model.Aluno;
import br.edu.pucminas.moeda.model.Professor;
import br.edu.pucminas.moeda.model.Transacao;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;

import java.util.Locale;

/**
 * Envia os emails de transacao em segundo plano (@Async).
 * Falhas no SMTP sao tratadas por EnvioEmailService: o envio de moedas ja foi gravado e nao e desfeito.
 */
@Service
public class EmailTransacaoService {
    private final EnvioEmailService envioEmailService;

    public EmailTransacaoService(EnvioEmailService envioEmailService) {
        this.envioEmailService = envioEmailService;
    }

    @Async
    public void enviarConfirmacaoAoProfessor(Professor professor, Aluno aluno, Transacao transacao) {
        Context context = criarContexto(transacao);
        context.setVariable("nomeDestinatario", professor.getNome());
        context.setVariable("nomeAluno", aluno.getNome());

        enviar(professor.getEmail(), "Confirmação de envio de moedas",
                "email/confirmacao-envio-professor", context);
    }

    @Async
    public void notificarAluno(Professor professor, Aluno aluno, Transacao transacao) {
        Context context = criarContexto(transacao);
        context.setVariable("nomeDestinatario", aluno.getNome());
        context.setVariable("nomeProfessor", professor.getNome());

        enviar(aluno.getEmail(), "Você recebeu moedas de reconhecimento",
                "email/notificacao-recebimento-aluno", context);
    }

    private Context criarContexto(Transacao transacao) {
        Context context = new Context(Locale.forLanguageTag("pt-BR"));
        context.setVariable("quantidade", transacao.getValor());
        context.setVariable("motivo", transacao.getMotivo());
        return context;
    }

    private void enviar(String destinatario, String assunto, String template, Context context) {
        envioEmailService.enviarHtml(destinatario, assunto, template, context, null);
    }
}
