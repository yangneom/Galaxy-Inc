package com.galaxyinc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.galaxyinc.security.PasswordHasher;
import com.galaxyinc.service.PayrollCalculator;
import com.galaxyinc.service.Validation;
import com.galaxyinc.service.ValidationException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/** Tests that need no database. */
class RulesTest {
    private static BigDecimal n(String value) {
        return new BigDecimal(value);
    }

    @Test
    void passwordHashesAreSaltedAndVerifiable() {
        String first = PasswordHasher.hash("sample123");
        assertTrue(PasswordHasher.matches("sample123", first));
        assertFalse(PasswordHasher.matches("sample124", first));
        assertFalse(first.equals(PasswordHasher.hash("sample123")));
    }

    @Test
    void payIncludesOvertimeAndDeductions() {
        // 20 days x 640, plus 4 hours x 80 x 1.25, minus 500
        assertEquals(n("12700.00"), PayrollCalculator.netPay(n("640"), n("20"), n("4"), n("500")));
    }

    @Test
    void impossiblePayValuesAreRejected() {
        assertThrows(ValidationException.class, () -> PayrollCalculator.netPay(n("640"), n("32"), n("0"), n("0")));
        assertThrows(ValidationException.class, () -> PayrollCalculator.netPay(n("640"), n("1"), n("0"), n("999")));
    }

    @Test
    void badInputIsRejected() {
        assertThrows(ValidationException.class, () -> Validation.password("password"));
        assertThrows(ValidationException.class, () -> Validation.username("a b"));
        assertThrows(ValidationException.class, () -> Validation.amount("-1", "Price", false));
        assertThrows(ValidationException.class, () -> Validation.amount("1.999", "Price", false));
        assertThrows(ValidationException.class, () -> Validation.wholeNumber("2.5", "Stock"));
        assertThrows(ValidationException.class, () -> Validation.text("   ", "Name", 10));
    }
}
