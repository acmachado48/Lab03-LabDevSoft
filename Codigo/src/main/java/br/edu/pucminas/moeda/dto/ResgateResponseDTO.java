package br.edu.pucminas.moeda.dto;

import br.edu.pucminas.moeda.model.Resgate;
import java.time.LocalDateTime;

/** qrCodeCupom: imagem PNG (data URI) que representa o codigoCupom, para exibir no front-end. */
public record ResgateResponseDTO(Long id, LocalDateTime dataResgate, String codigoCupom, String qrCodeCupom,
                                 String descricaoVantagem, String nomeEmpresa, Integer valor) {
    public static ResgateResponseDTO fromEntity(Resgate resgate, String qrCodeCupom) {
        return new ResgateResponseDTO(
                resgate.getId(),
                resgate.getDataResgate(),
                resgate.getCodigoCupom(),
                qrCodeCupom,
                resgate.getVantagem().getDescricao(),
                resgate.getVantagem().getEmpresa().getNome(),
                resgate.getValor()
        );
    }
}
