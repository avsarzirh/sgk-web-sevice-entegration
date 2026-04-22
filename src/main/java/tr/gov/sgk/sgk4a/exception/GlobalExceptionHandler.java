package tr.gov.sgk.sgk4a.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tr.gov.sgk.sgk4a.model.dto.SgkApiResponse;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Tüm API çağrılarındaki hataları merkezi olarak yakalayıp SgkApiResponse
 * formatında döndürür.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * SGK servislerinden dönen veya servise özgü iş kuralı hataları.
     */
    @ExceptionHandler(SgkException.class)
    public ResponseEntity<SgkApiResponse<Void>> handleSgkException(SgkException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(SgkApiResponse.error(ex.getSonucKodu().getKod(), ex.getMessage()));
    }

    /**
     * @Valid ile RequestBody içindeki DTO doğrulama hataları.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<SgkApiResponse<List<String>>> handleValidationErrors(MethodArgumentNotValidException ex) {
        List<String> errors = ex.getBindingResult().getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.toList());

        String errorMessage = "Validasyon Hatası: " + String.join(", ", errors);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(SgkApiResponse.error(-101, errorMessage));
    }

    /**
     * Parametre bazlı doğrulamalardan (ConstraintViolation) dönen hatalar.
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<SgkApiResponse<List<String>>> handleConstraintViolationException(
            ConstraintViolationException ex) {
        List<String> errors = ex.getConstraintViolations()
                .stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.toList());

        String errorMessage = "Parametre Hatası: " + String.join(", ", errors);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(SgkApiResponse.error(-101, errorMessage));
    }

    /**
     * Beklenmeyen diğer tüm sistem hataları.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<SgkApiResponse<Void>> handleGenericException(Exception ex) {
        // Log the actual exception for debugging
        ex.printStackTrace();

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(SgkApiResponse.error(-101, "Sistem hatası oluştu: " + ex.getMessage()));
    }
}
