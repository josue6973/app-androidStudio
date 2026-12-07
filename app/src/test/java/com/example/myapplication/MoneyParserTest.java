package com.example.myapplication;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import org.junit.Test;

public class MoneyParserTest {
    @Test
    public void parseToCents_acceptsWholePesos() {
        assertEquals(125_000, MoneyParser.parseToCents("1250"));
    }

    @Test
    public void parseToCents_acceptsDotAndCommaDecimals() {
        assertEquals(125_050, MoneyParser.parseToCents("1250.50"));
        assertEquals(125_050, MoneyParser.parseToCents("1250,50"));
        assertEquals(1_250, MoneyParser.parseToCents("12.5"));
    }

    @Test
    public void parseToCents_rejectsInvalidAmounts() {
        assertThrows(IllegalArgumentException.class, () -> MoneyParser.parseToCents(""));
        assertThrows(IllegalArgumentException.class, () -> MoneyParser.parseToCents("."));
        assertThrows(IllegalArgumentException.class, () -> MoneyParser.parseToCents("12.345"));
        assertThrows(IllegalArgumentException.class, () -> MoneyParser.parseToCents("-10"));
        assertThrows(IllegalArgumentException.class, () -> MoneyParser.parseToCents("1,250.50"));
    }

    @Test
    public void parseToCents_rejectsZero() {
        assertThrows(IllegalArgumentException.class, () -> MoneyParser.parseToCents("0.00"));
    }
}
