package br.edu.pucminas.moeda.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Map;

/**
 * Representacao visual do codigo do cupom. O QR Code nao substitui o codigo textual:
 * apenas o codifica para ser escaneado pelo celular na troca presencial.
 */
@Service
public class QrCodeService {
    private static final int TAMANHO_PADRAO = 250;

    /** Imagem PNG do QR Code com o texto informado. */
    public byte[] gerarPng(String conteudo) {
        try {
            BitMatrix matriz = new QRCodeWriter().encode(conteudo, BarcodeFormat.QR_CODE,
                    TAMANHO_PADRAO, TAMANHO_PADRAO, Map.of(EncodeHintType.MARGIN, 1));
            ByteArrayOutputStream saida = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matriz, "PNG", saida);
            return saida.toByteArray();
        } catch (WriterException | IOException exception) {
            throw new IllegalStateException("Não foi possível gerar o QR Code do cupom", exception);
        }
    }

    /** Mesma imagem em data URI, pronta para o atributo src de uma tag img no front-end. */
    public String gerarDataUri(String conteudo) {
        return "data:image/png;base64," + Base64.getEncoder().encodeToString(gerarPng(conteudo));
    }
}
