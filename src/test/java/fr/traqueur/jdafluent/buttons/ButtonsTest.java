package fr.traqueur.jdafluent.buttons;

import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.components.buttons.ButtonStyle;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class ButtonsTest {

    private Buttons buttons;

    @BeforeEach
    void setUp() {
        buttons = new Buttons();
    }

    @AfterEach
    void tearDown() {
        buttons.shutdown();
    }

    @Test
    void register_returnsButtonFactory() {
        ButtonFactory factory = buttons.register("test", event -> {});

        assertNotNull(factory);
        assertEquals("test", factory.getBaseId());
    }

    @Test
    void register_withBiConsumer_returnsButtonFactory() {
        ButtonFactory factory = buttons.register("test", (event, data) -> {});

        assertNotNull(factory);
        assertEquals("test", factory.getBaseId());
    }

    @Test
    void oneShot_createsButtonWithUniqueId() {
        Button button = buttons.oneShot(ButtonStyle.PRIMARY, "Click", Duration.ofMinutes(1), event -> {});

        assertNotNull(button);
        assertNotNull(button.getCustomId());
        assertFalse(button.getCustomId().isEmpty());
        assertEquals("Click", button.getLabel());
        assertEquals(ButtonStyle.PRIMARY, button.getStyle());
    }

    @Test
    void oneShot_createsUniqueIdsEachTime() {
        Button button1 = buttons.oneShot(ButtonStyle.PRIMARY, "Click", Duration.ofMinutes(1), event -> {});
        Button button2 = buttons.oneShot(ButtonStyle.PRIMARY, "Click", Duration.ofMinutes(1), event -> {});

        assertNotEquals(button1.getCustomId(), button2.getCustomId());
    }

    @Test
    void temporary_createsButtonWithUniqueId() {
        Button button = buttons.temporary(ButtonStyle.SECONDARY, "Temp", Duration.ofMinutes(1), event -> {});

        assertNotNull(button);
        assertNotNull(button.getCustomId());
        assertEquals("Temp", button.getLabel());
        assertEquals(ButtonStyle.SECONDARY, button.getStyle());
    }

    @Test
    void group_createsOneShotGroup() {
        OneShotGroup group = buttons.group(Duration.ofMinutes(1));

        assertNotNull(group);
    }

    @Test
    void asListener_returnsNonNull() {
        assertNotNull(buttons.asListener());
    }
}