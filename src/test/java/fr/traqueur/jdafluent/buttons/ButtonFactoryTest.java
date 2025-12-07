package fr.traqueur.jdafluent.buttons;

import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.components.buttons.ButtonStyle;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ButtonFactoryTest {

    private ButtonFactory factory;

    @BeforeEach
    void setUp() {
        factory = new ButtonFactory("test-handler");
    }

    @Test
    void getBaseId_returnsCorrectId() {
        assertEquals("test-handler", factory.getBaseId());
    }

    @Test
    void create_withoutData_returnsButtonWithBaseId() {
        Button button = factory.create(ButtonStyle.PRIMARY, "Click me");

        assertEquals("test-handler", button.getCustomId());
        assertEquals("Click me", button.getLabel());
        assertEquals(ButtonStyle.PRIMARY, button.getStyle());
    }

    @Test
    void create_withSingleData_encodesInId() {
        Button button = factory.create(ButtonStyle.PRIMARY, "Click me", "value1");

        assertEquals("test-handler::value1", button.getCustomId());
    }

    @Test
    void create_withMultipleData_encodesAllInId() {
        Button button = factory.create(ButtonStyle.PRIMARY, "Click me", "user", 123, true);

        assertEquals("test-handler::user::123::true", button.getCustomId());
    }

    @Test
    void primary_createsCorrectStyle() {
        Button button = factory.primary("Label");

        assertEquals(ButtonStyle.PRIMARY, button.getStyle());
        assertEquals("Label", button.getLabel());
    }

    @Test
    void secondary_createsCorrectStyle() {
        Button button = factory.secondary("Label");

        assertEquals(ButtonStyle.SECONDARY, button.getStyle());
    }

    @Test
    void success_createsCorrectStyle() {
        Button button = factory.success("Label");

        assertEquals(ButtonStyle.SUCCESS, button.getStyle());
    }

    @Test
    void danger_createsCorrectStyle() {
        Button button = factory.danger("Label");

        assertEquals(ButtonStyle.DANGER, button.getStyle());
    }

    @Test
    void primary_withData_encodesCorrectly() {
        Button button = factory.primary("Buy", "product", 5);

        assertEquals("test-handler::product::5", button.getCustomId());
        assertEquals(ButtonStyle.PRIMARY, button.getStyle());
    }

    @Test
    void primary_withEmoji_setsEmoji() {
        Button button = factory.emojiPrimary("🎫", "Support");

        assertNotNull(button.getEmoji());
        assertEquals("🎫", button.getEmoji().getName());
        assertEquals("Support", button.getLabel());
    }

    @Test
    void danger_withEmojiAndData_combinesAll() {
        Button button = factory.emojiDanger("🗑", "Delete", 456);

        assertEquals("test-handler::456", button.getCustomId());
        assertEquals(ButtonStyle.DANGER, button.getStyle());
        assertNotNull(button.getEmoji());
        assertEquals("🗑", button.getEmoji().getName());
        assertEquals("Delete", button.getLabel());
    }
}