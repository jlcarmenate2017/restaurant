package uy.com.meimporta.restaurant.configdb.services;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uy.com.meimporta.restaurant.config.RestaurantConfig;
import uy.com.meimporta.restaurant.configdb.entity.QRTableGenerated;
import uy.com.meimporta.restaurant.interceptors.TenantContextHolder;
import uy.com.meimporta.restaurant.tenant.entities.admin.StoreTable;
import uy.com.meimporta.restaurant.configdb.repository.QRTableGeneratedRepository;
import uy.com.meimporta.restaurant.tenant.repositories.admin.StoreTableRepository;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
@RequiredArgsConstructor
public class QrTableService {
  private final RestaurantConfig config;
  private final QRTableGeneratedRepository repository;
  private final StoreTableRepository storeTableRepository;

  @Transactional
  public byte[] generateQRCodeByTable(Long tableId) throws IOException, WriterException {
    repository.deleteByTableIdAndTenantId(tableId, TenantContextHolder.getContext().getTenantId());
    StoreTable storeTable = storeTableRepository.findById(tableId)
            .orElseThrow(() -> new RuntimeException("Table " + tableId + " not found"));
    QRTableGenerated generated = repository.save(
            QRTableGenerated.builder()
                    .tableId(tableId)
                    .tenantId(TenantContextHolder.getContext().getTenantId())
                    .build());
    return generateQRCodeWithText(getUrl(generated), storeTable.getName(), 450, 450);
  }

  private String getUrl(QRTableGenerated generated) {
    return config.getBaseUrl() + "/api/auth/magic-link/" + generated.getId();
  }

  public byte[] generateQRCodeWithText(String url, String text, int qrWidth, int qrHeight)
          throws WriterException, IOException {
    QRCodeWriter qrCodeWriter = new QRCodeWriter();
    BitMatrix bitMatrix = qrCodeWriter.encode(url, BarcodeFormat.QR_CODE, qrWidth, qrHeight);
    BufferedImage qrImage = MatrixToImageWriter.toBufferedImage(bitMatrix);
    int textHeight = 40;
    int finalHeight = qrHeight + textHeight;
    BufferedImage combined = new BufferedImage(qrWidth, finalHeight, BufferedImage.TYPE_INT_RGB);
    Graphics2D g = combined.createGraphics();
    g.setColor(Color.WHITE);
    g.fillRect(0, 0, qrWidth, finalHeight);
    g.drawImage(qrImage, 0, 0, null);
    g.setColor(Color.BLACK);
    g.setFont(new Font("Arial", Font.BOLD, 20));
    FontMetrics fm = g.getFontMetrics();
    int textWidth = fm.stringWidth(text);
    int x = (qrWidth - textWidth) / 2;
    int y = qrHeight + ((textHeight - fm.getHeight()) / 2) + fm.getAscent();
    g.drawString(text, x, y);
    g.dispose();
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    ImageIO.write(combined, "PNG", outputStream);
    return outputStream.toByteArray();
  }
}
