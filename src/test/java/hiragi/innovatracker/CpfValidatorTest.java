package hiragi.innovatracker;

import hiragi.innovatracker.validation.CpfValidator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CpfValidatorTest {

    @Test
    void aceitaCpfValidoComOuSemMascara() {
        assertTrue(CpfValidator.isValido("52998224725"));
        assertTrue(CpfValidator.isValido("529.982.247-25"));
    }

    @Test
    void rejeitaCpfInvalido() {
        assertFalse(CpfValidator.isValido("12345678901"));
        assertFalse(CpfValidator.isValido("11111111111"));
        assertFalse(CpfValidator.isValido("123"));
    }

    @Test
    void removeMascara() {
        assertEquals("52998224725", CpfValidator.somenteDigitos("529.982.247-25"));
    }
}
