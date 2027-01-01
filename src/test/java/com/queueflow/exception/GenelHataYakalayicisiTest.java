package com.queueflow.exception;

import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class GenelHataYakalayicisiTest {
    private final GenelHataYakalayicisi handler = new GenelHataYakalayicisi();
    private final MockHttpServletRequest request = new MockHttpServletRequest("POST","/example");
    private void ornek(String value) {}
    private MethodArgumentNotValidException hata(boolean fieldError) throws Exception {
        var binding = new BeanPropertyBindingResult(new Object(),"ornek");
        if (fieldError) binding.addError(new FieldError("ornek","ad","Ad gerekli"));
        var parameter = new MethodParameter(getClass().getDeclaredMethod("ornek",String.class),0);
        return new MethodArgumentNotValidException(parameter,binding);
    }
    @Test void alanHatasiMesajiVeYoluDoner() throws Exception {
        var response = handler.dogrulamaHatasiniYakala(hata(true),request);
        assertEquals(HttpStatus.BAD_REQUEST,response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("DOGRULAMA_BASARISIZ",response.getBody().kod());
        assertEquals("ad: Ad gerekli",response.getBody().mesaj());
        assertEquals("/example",response.getBody().yol());
    }
    @Test void alanHatasiYoksaGenelMesajDoner() throws Exception {
        var response = handler.dogrulamaHatasiniYakala(hata(false),request);
        assertEquals("İstek doğrulaması başarısız",response.getBody().mesaj());
    }
    @Test void kisitVeBeklenmeyenHatalarFarkliYanitaDonusur() {
        var validation = handler.kisitHatasiniYakala(new ConstraintViolationException(Set.of()),request);
        assertEquals(HttpStatus.BAD_REQUEST,validation.getStatusCode());
        assertEquals(400,validation.getBody().durum());
        var unexpected = handler.beklenmeyenHatayiYakala(new IllegalStateException("ayrinti"),request);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR,unexpected.getStatusCode());
        assertEquals("IC_HATA",unexpected.getBody().kod());
        assertEquals("Beklenmeyen bir hata oluştu",unexpected.getBody().mesaj());
    }
}
