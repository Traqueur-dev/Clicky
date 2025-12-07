package fr.traqueur.jdafluent.buttons;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ButtonDataTest {

    @Test
    void encode_singleValue() {
        String encoded = ButtonData.encode("hello");
        assertEquals("hello", encoded);
    }

    @Test
    void encode_multipleValues() {
        String encoded = ButtonData.encode("hello", 123, true);
        assertEquals("hello::123::true", encoded);
    }

    @Test
    void encode_emptyArray() {
        String encoded = ButtonData.encode();
        assertEquals("", encoded);
    }

    @Test
    void parse_singleValue() {
        ButtonData data = ButtonData.parse("hello");

        assertEquals(1, data.size());
        assertEquals("hello", data.get(0));
    }

    @Test
    void parse_multipleValues() {
        ButtonData data = ButtonData.parse("hello::123::true");

        assertEquals(3, data.size());
        assertEquals("hello", data.get(0));
        assertEquals(123, data.getInt(1));
        assertTrue(data.getBoolean(2));
    }

    @Test
    void parse_empty() {
        ButtonData data = ButtonData.parse("");

        assertTrue(data.isEmpty());
        assertEquals(0, data.size());
    }

    @Test
    void empty_returnsEmptyInstance() {
        ButtonData data = ButtonData.empty();

        assertTrue(data.isEmpty());
        assertEquals(0, data.size());
    }

    @Test
    void getLong_parsesCorrectly() {
        ButtonData data = ButtonData.parse("9876543210");

        assertEquals(9876543210L, data.getLong(0));
    }

    @Test
    void getEnum_parsesCorrectly() {
        ButtonData data = ButtonData.parse("SECONDARY");

        assertEquals(TestEnum.SECONDARY, data.getEnum(0, TestEnum.class));
    }

    @Test
    void getInt_throwsOnInvalidValue() {
        ButtonData data = ButtonData.parse("notanumber");

        assertThrows(NumberFormatException.class, () -> data.getInt(0));
    }

    @Test
    void getEnum_throwsOnInvalidValue() {
        ButtonData data = ButtonData.parse("INVALID");

        assertThrows(IllegalArgumentException.class, () -> data.getEnum(0, TestEnum.class));
    }

    enum TestEnum {
        PRIMARY, SECONDARY
    }
}