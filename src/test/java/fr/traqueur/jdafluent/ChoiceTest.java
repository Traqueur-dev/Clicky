package fr.traqueur.jdafluent;

import net.dv8tion.jda.api.components.buttons.ButtonStyle;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChoiceTest {

    @Test
    void of_withLabel_createsPrimaryStyle() {
        Choice<String> choice = Choice.of("Click me", "value");

        assertEquals(ButtonStyle.PRIMARY, choice.style());
        assertNull(choice.emoji());
        assertEquals("Click me", choice.label());
        assertEquals("value", choice.value());
    }

    @Test
    void of_withEmojiAndLabel_createsPrimaryStyle() {
        Choice<String> choice = Choice.of("🎫", "Click me", "value");

        assertEquals(ButtonStyle.PRIMARY, choice.style());
        assertEquals("🎫", choice.emoji());
        assertEquals("Click me", choice.label());
        assertEquals("value", choice.value());
    }

    @Test
    void primary_withoutEmoji() {
        Choice<Integer> choice = Choice.primary("Label", 42);

        assertEquals(ButtonStyle.PRIMARY, choice.style());
        assertNull(choice.emoji());
        assertEquals("Label", choice.label());
        assertEquals(42, choice.value());
    }

    @Test
    void secondary_withEmoji() {
        Choice<String> choice = Choice.secondary("⚙", "Settings", "settings");

        assertEquals(ButtonStyle.SECONDARY, choice.style());
        assertEquals("⚙", choice.emoji());
        assertEquals("Settings", choice.label());
    }

    @Test
    void success_withoutEmoji() {
        Choice<Boolean> choice = Choice.success("Confirm", true);

        assertEquals(ButtonStyle.SUCCESS, choice.style());
        assertNull(choice.emoji());
        assertEquals(true, choice.value());
    }

    @Test
    void danger_withEmoji() {
        Choice<String> choice = Choice.danger("🗑", "Delete", "delete");

        assertEquals(ButtonStyle.DANGER, choice.style());
        assertEquals("🗑", choice.emoji());
        assertEquals("Delete", choice.label());
    }

    @Test
    void fullLabel_withoutEmoji_returnsLabel() {
        Choice<String> choice = Choice.of("Click me", "value");

        assertEquals("Click me", choice.fullLabel());
    }

    @Test
    void fullLabel_withEmoji_returnsCombined() {
        Choice<String> choice = Choice.of("🎫", "Support", "support");

        assertEquals("🎫 Support", choice.fullLabel());
    }

    @Test
    void genericType_worksWithEnum() {
        Choice<TestEnum> choice = Choice.primary("Option A", TestEnum.OPTION_A);

        assertEquals(TestEnum.OPTION_A, choice.value());
    }

    enum TestEnum {
        OPTION_A, OPTION_B
    }
}