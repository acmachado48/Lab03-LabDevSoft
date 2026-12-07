package br.edu.pucminas.moeda.service;

import br.edu.pucminas.moeda.exception.BusinessException;
import br.edu.pucminas.moeda.repository.UsuarioRepository;
import org.springframework.stereotype.Component;

@Component
public class ValidadorCredenciais {

    private final UsuarioRepository usuarioRepository;

    public ValidadorCredenciais(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    /** Novo usuario: e-mail e login precisam estar livres em todo o sistema. */
    public void validarDisponiveis(String email, String login) {
        if (usuarioRepository.existsByEmail(email)) {
            throw new BusinessException("Ja existe um usuario cadastrado com este e-mail");
        }
        if (usuarioRepository.existsByLogin(login)) {
            throw new BusinessException("Ja existe um usuario cadastrado com este login");
        }
    }

    /** Edicao: ignora o proprio usuario que esta sendo alterado. */
    public void validarDisponiveis(String email, String login, Long idAtual) {
        if (usuarioRepository.existsByEmailAndIdNot(email, idAtual)) {
            throw new BusinessException("Ja existe um usuario cadastrado com este e-mail");
        }
        if (usuarioRepository.existsByLoginAndIdNot(login, idAtual)) {
            throw new BusinessException("Ja existe um usuario cadastrado com este login");
        }
    }
}
