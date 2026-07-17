package com.techmedic.crashcart.shared;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.oned.Code128Writer;
import com.google.zxing.qrcode.QRCodeWriter;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Service
public class BarcodeService {

    private static final int BARCODE_WIDTH = 350;
    private static final int BARCODE_HEIGHT = 100;
    private static final int TEXT_AREA_HEIGHT = 55;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public byte[] generateLotLabel(String barcodeValue, String itemName,
                                   String lotNumber, LocalDate expirationDate) {
        try {
            // 1. Generar la imagen del código de barras con ZXing
            Code128Writer writer = new Code128Writer();
            BitMatrix matrix = writer.encode(barcodeValue, BarcodeFormat.CODE_128,
                    BARCODE_WIDTH, BARCODE_HEIGHT, null);
            BufferedImage barcodeImage = MatrixToImageWriter.toBufferedImage(matrix);

            // 2. Crear una imagen más alta que incluye el barcode + área de texto
            int totalHeight = BARCODE_HEIGHT + TEXT_AREA_HEIGHT;
            BufferedImage label = new BufferedImage(BARCODE_WIDTH, totalHeight,
                    BufferedImage.TYPE_INT_RGB);

            Graphics2D g = label.createGraphics();

            // Fondo blanco
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, BARCODE_WIDTH, totalHeight);

            // Dibujar el barcode en la parte superior
            g.drawImage(barcodeImage, 0, 0, null);

            // Configurar texto
            g.setColor(Color.BLACK);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            // Código de barras centrado (ej: CP-00000001)
            g.setFont(new Font("Monospaced", Font.BOLD, 12));
            drawCentered(g, barcodeValue, BARCODE_WIDTH, BARCODE_HEIGHT + 14);

            // Nombre del ítem (truncado si es muy largo)
            g.setFont(new Font("SansSerif", Font.PLAIN, 10));
            String nameDisplay = itemName.length() > 50
                    ? itemName.substring(0, 47) + "..."
                    : itemName;
            drawCentered(g, nameDisplay, BARCODE_WIDTH, BARCODE_HEIGHT + 28);

            // Lote y vencimiento
            g.setFont(new Font("SansSerif", Font.BOLD, 10));
            String lotInfo = "Lote: " + lotNumber;
            String expInfo = "Vence: " + (expirationDate != null
                    ? expirationDate.format(DATE_FORMAT) : "N/A");
            drawCentered(g, lotInfo + "   " + expInfo, BARCODE_WIDTH, BARCODE_HEIGHT + 44);

            g.dispose();

            // 3. Convertir la imagen a bytes PNG
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            ImageIO.write(label, "PNG", out);
            return out.toByteArray();

        } catch (IOException e) {
            throw new RuntimeException("Error generando el código de barras", e);
        }
    }

    public byte[] generateQrBytes(String value) {
        try {
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix matrix = writer.encode(value, BarcodeFormat.QR_CODE, 200, 200,
                    Map.of(EncodeHintType.MARGIN, 1));
            BufferedImage image = MatrixToImageWriter.toBufferedImage(matrix);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            ImageIO.write(image, "PNG", out);
            return out.toByteArray();
        } catch (WriterException | IOException e) {
            throw new RuntimeException("Error generando el código QR", e);
        }
    }

    private void drawCentered(Graphics2D g, String text, int width, int y) {
        FontMetrics metrics = g.getFontMetrics();
        int x = (width - metrics.stringWidth(text)) / 2;
        g.drawString(text, x, y);
    }
}
