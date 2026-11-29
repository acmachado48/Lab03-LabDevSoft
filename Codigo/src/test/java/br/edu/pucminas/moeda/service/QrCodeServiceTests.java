package br.edu.pucminas.moeda.service;

import com.google.zxing.BinaryBitmap;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.QRCodeReader;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QrCodeServiceTests {
    private final QrCodeService service = new QrCodeService();

    @Test
    void qrCodeEscaneadoDevolveOCodigoDoCupom() throws Exception {
        byte[] png = service.gerarPng("AB12CD34");

        assertEquals("AB12CD34", ler(png));
    }

    @Test
    void dataUriContemOMesmoPng() throws Exception {
        String dataUri = service.gerarDataUri("AB12CD34");

        assertTrue(dataUri.startsWith("data:image/png;base64,"));
        byte[] png = Base64.getDecoder().decode(dataUri.substring("data:image/png;base64,".length()));
        assertEquals("AB12CD34", ler(png));
    }

    private String ler(byte[] png) throws Exception {
        BufferedImage imagem = ImageIO.read(new ByteArrayInputStream(png));
        BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(new BufferedImageLuminanceSource(imagem)));
        return new QRCodeReader().decode(bitmap).getText();
    }
}
