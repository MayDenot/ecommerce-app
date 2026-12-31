package com.example.backend.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GlobalExceptionHandlerTest {
    @Test
    void demoAccountChangesAndDeletionReturnForbiddenWithASecurityMessage() {
        var response = new GlobalExceptionHandler()
                .handleDemoAccountReadOnly(new DemoAccountReadOnlyException());

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertEquals(
                "Por seguridad, la cuenta de demostración no se puede eliminar ni modificar.",
                response.getBody().message()
        );
    }
}
