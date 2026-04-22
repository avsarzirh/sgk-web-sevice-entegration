package tr.gov.sgk.sgk4a.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tr.gov.sgk.sgk4a.exception.SgkException;
import tr.gov.sgk.sgk4a.model.enums.SgkSonucKodu;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * SGK servislerinden dönen byte[] (PDF) dizisini dosya sistemine kaydetmek için
 * yardımcı sınıf.
 */
@Slf4j
@Component
public class PdfUtil {

    private final String outputDir = "./sgk-pdf-output"; // TODO: Configden alınabilir

    public Path savePdfToFileSystem(byte[] pdfBytes, String prefix, long referansKodu) {
        if (pdfBytes == null || pdfBytes.length == 0) {
            throw new SgkException(SgkSonucKodu.HATA, "Kaydedilecek PDF verisi boş olamaz!");
        }

        try {
            Path dirPath = Paths.get(outputDir);
            if (!Files.exists(dirPath)) {
                Files.createDirectories(dirPath);
            }

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = String.format("%s_%d_%s.pdf", prefix, referansKodu, timestamp);
            Path filePath = dirPath.resolve(fileName);

            Files.write(filePath, pdfBytes, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            log.info("PDF başarıyla kaydedildi: {}", filePath.toAbsolutePath());

            return filePath;

        } catch (IOException e) {
            log.error("PDF kaydetme hatası: ", e);
            throw new SgkException(SgkSonucKodu.SISTEM_HATASI, "PDF diske kaydedilemedi: " + e.getMessage());
        }
    }
}
