package fr.traqueur.jdafluent.selects;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SelectOptionTest {

    @Test
    void of_withLabelAndValue() {
        SelectOption<String> option = SelectOption.of("Label", "value");

        assertEquals("Label", option.label());
        assertEquals("value", option.value());
        assertNull(option.description());
        assertNull(option.emoji());
        assertFalse(option.isDefault());
    }

    @Test
    void withEmoji_createsOptionWithEmoji() {
        SelectOption<String> option = SelectOption.withEmoji("🎮", "Gamer", "gamer");

        assertEquals("🎮", option.emoji());
        assertEquals("Gamer", option.label());
        assertEquals("gamer", option.value());
        assertNull(option.description());
    }

    @Test
    void withDescription_createsOptionWithDescription() {
        SelectOption<String> option = SelectOption.withDescription("Gamer", "For gaming enthusiasts", "gamer");

        assertEquals("Gamer", option.label());
        assertEquals("For gaming enthusiasts", option.description());
        assertEquals("gamer", option.value());
        assertNull(option.emoji());
    }

    @Test
    void full_createsOptionWithAll() {
        SelectOption<String> option = SelectOption.full("🎮", "Gamer", "For gaming enthusiasts", "gamer");

        assertEquals("🎮", option.emoji());
        assertEquals("Gamer", option.label());
        assertEquals("For gaming enthusiasts", option.description());
        assertEquals("gamer", option.value());
    }

    @Test
    void asDefault_setsDefault() {
        SelectOption<String> option = SelectOption.of("Label", "value").asDefault();

        assertTrue(option.isDefault());
    }

    @Test
    void defaultSelected_setsDefaultValue() {
        SelectOption<String> option = SelectOption.of("Label", "value").defaultSelected(true);
        assertTrue(option.isDefault());

        SelectOption<String> notDefault = option.defaultSelected(false);
        assertFalse(notDefault.isDefault());
    }

    @Test
    void description_addsDescription() {
        SelectOption<String> option = SelectOption.of("Label", "value")
                .description("A description");

        assertEquals("A description", option.description());
    }

    @Test
    void emoji_addsEmoji() {
        SelectOption<String> option = SelectOption.of("Label", "value")
                .emoji("🎮");

        assertEquals("🎮", option.emoji());
    }

    @Test
    void getEmoji_returnsEmojiObject() {
        SelectOption<String> option = SelectOption.withEmoji("🎮", "Label", "value");

        assertNotNull(option.getEmoji());
        assertEquals("🎮", option.getEmoji().getName());
    }

    @Test
    void getEmoji_returnsNullWhenNoEmoji() {
        SelectOption<String> option = SelectOption.of("Label", "value");

        assertNull(option.getEmoji());
    }

    @Test
    void immutability_returnsNewInstances() {
        SelectOption<String> original = SelectOption.of("Label", "value");
        SelectOption<String> withEmoji = original.emoji("🎮");
        SelectOption<String> withDescription = original.description("Desc");

        assertNull(original.emoji());
        assertNull(original.description());
        assertEquals("🎮", withEmoji.emoji());
        assertEquals("Desc", withDescription.description());
    }

    @Test
    void genericType_worksWithEnum() {
        SelectOption<TestEnum> option = SelectOption.of("Option A", TestEnum.OPTION_A);

        assertEquals(TestEnum.OPTION_A, option.value());
    }

    enum TestEnum {
        OPTION_A, OPTION_B
    }
}