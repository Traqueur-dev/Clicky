package fr.traqueur.clicky.buttons;

import fr.traqueur.clicky.InteractionMessages;
import fr.traqueur.clicky.Mocks;
import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static fr.traqueur.clicky.Mocks.buttonEvent;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;

class OneShotGroupTest {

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
    void firstClick_invalidatesTheWholeGroup() {
        AtomicInteger yes = new AtomicInteger();
        AtomicInteger no = new AtomicInteger();
        OneShotGroup group = buttons.group(Duration.ofMinutes(1));
        Button yesButton = group.success("Yes", e -> yes.incrementAndGet());
        Button noButton = group.danger("No", e -> no.incrementAndGet());

        buttons.handle(buttonEvent(yesButton.getCustomId()));
        ButtonInteractionEvent late = buttonEvent(noButton.getCustomId());
        buttons.handle(late);

        assertEquals(1, yes.get());
        assertEquals(0, no.get());
        verify(late).reply(InteractionMessages.defaults().expired());
    }

    @Test
    void concurrentClicksOnDifferentButtons_runExactlyOneHandler() throws Exception {
        AtomicInteger calls = new AtomicInteger();
        OneShotGroup group = buttons.group(Duration.ofMinutes(1));
        List<Button> groupButtons = List.of(
                group.primary("A", e -> calls.incrementAndGet()),
                group.primary("B", e -> calls.incrementAndGet()),
                group.primary("C", e -> calls.incrementAndGet()));
        List<Runnable> clicks = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            ButtonInteractionEvent event = buttonEvent(groupButtons.get(i % 3).getCustomId());
            clicks.add(() -> buttons.handle(event));
        }

        Mocks.concurrently(clicks);

        assertEquals(1, calls.get());
    }

    @Test
    void cancel_defaultMessageIsEnglish() {
        OneShotGroup group = buttons.group(Duration.ofMinutes(1));
        Button cancel = group.cancel("Cancel");
        ButtonInteractionEvent event = buttonEvent(cancel.getCustomId());

        buttons.handle(event);

        verify(event).editMessage(OneShotGroup.DEFAULT_CANCELLED_MESSAGE);
        assertEquals("Cancelled.", OneShotGroup.DEFAULT_CANCELLED_MESSAGE);
    }

    @Test
    void emojiButton_acceptsCustomEmoji() {
        OneShotGroup group = buttons.group(Duration.ofMinutes(1));
        Button button = group.primary("<:clicky:123456789012345678>", "Custom", e -> {});

        assertNotNull(button.getEmoji());
        assertEquals("clicky", button.getEmoji().getName());
        assertEquals("Custom", button.getLabel());
    }
}
