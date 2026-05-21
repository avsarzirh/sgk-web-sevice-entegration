package tr.gov.sgk.core.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import tr.gov.sgk.sgk4a.exception.SgkException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * SGK servislerinden dönen veya servise özgü iş kuralı hataları.
     */
    @ExceptionHandler(SgkException.class)
    public ResponseEntity<Map<String, Object>> handleSgkException(SgkException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("sonucKodu", ex.getSonucKodu().getKod());
        response.put("sonucMesaj", ex.getMessage());
        response.put("sonucMesaji", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    /**
     * @Valid ile RequestBody içindeki DTO doğrulama hataları.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(MethodArgumentNotValidException ex) {
        List<String> errors = ex.getBindingResult().getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.toList());

        String errorMessage = "Validasyon Hatası: " + String.join(", ", errors);

        Map<String, Object> response = new HashMap<>();
        response.put("sonucKodu", -101);
        response.put("sonucMesaj", errorMessage);
        response.put("sonucMesaji", errorMessage);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    /**
     * Parametre bazlı doğrulamalardan (ConstraintViolation) dönen hatalar.
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, Object>> handleConstraintViolationException(ConstraintViolationException ex) {
        List<String> errors = ex.getConstraintViolations()
                .stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.toList());

        String errorMessage = "Parametre Hatası: " + String.join(", ", errors);

        Map<String, Object> response = new HashMap<>();
        response.put("sonucKodu", -101);
        response.put("sonucMesaj", errorMessage);
        response.put("sonucMesaji", errorMessage);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    /**
     * Beklenmeyen diğer tüm sistem hataları.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
        log.error("Sistem hatası:", ex);

        Map<String, Object> response = new HashMap<>();
        response.put("sonucKodu", -99);
        response.put("sonucMesaj", "Sistem hatası oluştu: " + ex.getMessage());
        response.put("sonucMesaji", "Sistem hatası oluştu: " + ex.getMessage());

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(response);
    }
}
