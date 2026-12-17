package com.queueflow.exception;

import com.queueflow.dto.response.ApiHataYaniti;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.Instant;

@RestControllerAdvice
public class GenelHataYakalayicisi {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiHataYaniti> dogrulamaHatasiniYakala(MethodArgumentNotValidException hata, HttpServletRequest httpIstek) {
        String mesaj = hata.getBindingResult().getFieldErrors().stream()
                .map(hata -> hata.getField() + ": " + hata.getDefaultMessage())
                .findFirst().orElse("İstek doğrulaması başarısız");
        return yanitOlustur(HttpStatus.BAD_REQUEST, "DOGRULAMA_BASARISIZ", mesaj, httpIstek);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiHataYaniti> kisitHatasiniYakala(ConstraintViolationException hata, HttpServletRequest httpIstek) {
        return yanitOlustur(HttpStatus.BAD_REQUEST, "DOGRULAMA_BASARISIZ", "İstek doğrulaması başarısız", httpIstek);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiHataYaniti> beklenmeyenHatayiYakala(Exception hata, HttpServletRequest httpIstek) {
        return yanitOlustur(HttpStatus.INTERNAL_SERVER_ERROR, "IC_HATA", "Beklenmeyen bir hata oluştu", httpIstek);
    }

    private ResponseEntity<ApiHataYaniti> yanitOlustur(HttpStatus durum, String kod, String mesaj, HttpServletRequest httpIstek) {
        return ResponseEntity.status(durum).body(new ApiHataYaniti(Instant.now(), durum.value(), kod, mesaj, httpIstek.getRequestURI()));
    }
}






