package com.fazz.abdurahiminventoryappprojecttwo.validation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class InputValidatorTest {

    private final InputValidator validator = new InputValidator();

    @Test
    public void username_isTrimmedAndAccepted() {
        ValidationResult<String> result = validator.validateUsername("  stock.manager_1 ");
        assertTrue(result.isValid());
        assertEquals("stock.manager_1", result.getValue());
    }

    @Test
    public void username_rejectsEmptyShortLongAndSymbols() {
        assertEquals(ValidationError.REQUIRED, validator.validateUsername("   ").getError());
        assertEquals(ValidationError.TOO_SHORT, validator.validateUsername("ab").getError());
        assertEquals(ValidationError.TOO_LONG, validator.validateUsername(repeat('a', 31)).getError());
        assertEquals(ValidationError.INVALID_CHARACTERS, validator.validateUsername("bad name").getError());
        assertEquals(ValidationError.INVALID_CHARACTERS, validator.validateUsername("drop';--").getError());
    }

    @Test
    public void loginUsername_onlyRequiresAValue() {
        assertTrue(validator.validateLoginUsername("legacy user").isValid());
        assertEquals(ValidationError.REQUIRED, validator.validateLoginUsername(null).getError());
    }

    @Test
    public void newPassword_enforcesLengthAndMix() {
        assertTrue(validator.validateNewPassword("abcdefg1").isValid());
        assertEquals(ValidationError.TOO_SHORT, validator.validateNewPassword("abc1").getError());
        assertEquals(ValidationError.TOO_LONG, validator.validateNewPassword(repeat('a', 64) + "1").getError());
        assertEquals(ValidationError.WEAK_PASSWORD, validator.validateNewPassword("abcdefgh").getError());
        assertEquals(ValidationError.WEAK_PASSWORD, validator.validateNewPassword("12345678").getError());
    }

    @Test
    public void newPassword_isNotTrimmed() {
        assertEquals(" secret12 ", validator.validateNewPassword(" secret12 ").getValue());
    }

    @Test
    public void itemName_collapsesWhitespace() {
        assertEquals("Printer Paper", validator.validateItemName("  Printer    Paper ").getValue());
    }

    @Test
    public void itemName_rejectsEmptyLongAndControlCharacters() {
        assertEquals(ValidationError.REQUIRED, validator.validateItemName("").getError());
        assertEquals(ValidationError.TOO_LONG, validator.validateItemName(repeat('x', 51)).getError());
        assertEquals(ValidationError.INVALID_CHARACTERS, validator.validateItemName("Box\u0007Tape").getError());
    }

    @Test
    public void quantity_acceptsBoundsAndLeadingZeros() {
        assertEquals(Integer.valueOf(0), validator.validateQuantity("0").getValue());
        assertEquals(Integer.valueOf(1_000_000), validator.validateQuantity("1000000").getValue());
        assertEquals(Integer.valueOf(7), validator.validateQuantity("0000000007").getValue());
    }

    @Test
    public void quantity_rejectsNegativeDecimalHugeAndText() {
        assertEquals(ValidationError.NOT_A_NUMBER, validator.validateQuantity("-1").getError());
        assertEquals(ValidationError.NOT_A_NUMBER, validator.validateQuantity("2.5").getError());
        assertEquals(ValidationError.NOT_A_NUMBER, validator.validateQuantity("ten").getError());
        assertEquals(ValidationError.OUT_OF_RANGE, validator.validateQuantity("1000001").getError());
        assertEquals(ValidationError.OUT_OF_RANGE, validator.validateQuantity("99999999999999").getError());
        assertEquals(ValidationError.REQUIRED, validator.validateQuantity(" ").getError());
    }

    @Test
    public void phone_stripsSeparatorsAndAllowsBlank() {
        assertEquals("+15555215554", validator.validatePhoneNumber("+1 (555) 521-5554").getValue());
        ValidationResult<String> blank = validator.validatePhoneNumber("  ");
        assertTrue(blank.isValid());
        assertEquals("", blank.getValue());
    }

    @Test
    public void phone_rejectsShortLongAndLetters() {
        assertFalse(validator.validatePhoneNumber("12345").isValid());
        assertFalse(validator.validatePhoneNumber("1234567890123456").isValid());
        assertEquals(ValidationError.INVALID_PHONE, validator.validatePhoneNumber("555-CALL-NOW").getError());
    }

    private static String repeat(char c, int count) {
        StringBuilder builder = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            builder.append(c);
        }
        return builder.toString();
    }
}
