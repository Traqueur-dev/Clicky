package fr.traqueur.clicky.buttons;

import fr.traqueur.clicky.InteractionMessages;
import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.components.buttons.ButtonStyle;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static fr.traqueur.clicky.Mocks.buttonEvent;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ButtonsHandleTest {

    private static final String EXPIRED = InteractionMessages.defaults().expired();
    private static final String ERROR = InteractionMessages.defaults().error();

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
    void permanentHandler_receivesDecodedData() {
        AtomicReference<ButtonData> received = new AtomicReference<>();
        ButtonFactory factory = buttons.register("buy", (event, data) -> received.set(data));
        Button button = factory.primary("Buy", 42L, "a::b", "");

        buttons.handle(buttonEvent(button.getCustomId()));

        assertEquals(List.of("42", "a::b", ""), received.get().parts());
    }

    @Test
    void permanentHandler_withoutData_matchesExactId() {
        AtomicInteger calls = new AtomicInteger();
        Button button = buttons.register("ping", event -> calls.incrementAndGet()).primary("Ping");

        buttons.handle(buttonEvent(button.getCustomId()));
        buttons.handle(buttonEvent(button.getCustomId()));

        assertEquals(2, calls.get());
    }

    @Test
    void oneShot_runsOnlyOnce_thenAnswersExpired() {
        AtomicInteger calls = new AtomicInteger();
        Button button = buttons.oneShot(ButtonStyle.PRIMARY, "Once", Duration.ofMinutes(1), e -> calls.incrementAndGet());

        buttons.handle(buttonEvent(button.getCustomId()));
        ButtonInteractionEvent second = buttonEvent(button.getCustomId());
        buttons.handle(second);

        assertEquals(1, calls.get());
        verify(second).reply(EXPIRED);
    }

    @Test
    void oneShot_concurrentClicks_runHandlerOnce() throws Exception {
        AtomicInteger calls = new AtomicInteger();
        Button button = buttons.oneShot(ButtonStyle.PRIMARY, "Once", Duration.ofMinutes(1), e -> calls.incrementAndGet());
        List<ButtonInteractionEvent> events = new ArrayList<>();
        for (int i = 0; i < 16; i++) {
            events.add(buttonEvent(button.getCustomId()));
        }

        clickConcurrently(events);

        assertEquals(1, calls.get());
    }

    @Test
    void temporary_allowsSeveralClicks() {
        AtomicInteger calls = new AtomicInteger();
        Button button = buttons.temporary(ButtonStyle.PRIMARY, "Again", Duration.ofMinutes(1), e -> calls.incrementAndGet());

        buttons.handle(buttonEvent(button.getCustomId()));
        buttons.handle(buttonEvent(button.getCustomId()));

        assertEquals(2, calls.get());
    }

    @Test
    void temporary_afterTimeout_answersExpired() throws InterruptedException {
        AtomicInteger calls = new AtomicInteger();
        Button button = buttons.temporary(ButtonStyle.PRIMARY, "Soon gone", Duration.ofMillis(1), e -> calls.incrementAndGet());
        Thread.sleep(30);

        ButtonInteractionEvent event = buttonEvent(button.getCustomId());
        buttons.handle(event);

        assertEquals(0, calls.get());
        verify(event).reply(EXPIRED);
    }

    @Test
    void unknownButton_answersExpired() {
        ButtonInteractionEvent event = buttonEvent("nobody-registered-this");

        buttons.handle(event);

        verify(event).reply(EXPIRED);
    }

    @Test
    void unknownButton_alreadyAcknowledged_doesNotReply() {
        ButtonInteractionEvent event = buttonEvent("nobody-registered-this");
        when(event.isAcknowledged()).thenReturn(true);

        buttons.handle(event);

        verify(event, never()).reply(anyString());
    }

    @Test
    void throwingHandler_isCaught_andAnswersError() {
        Button button = buttons.register("boom", event -> {
            throw new IllegalStateException("boom");
        }).primary("Boom");
        ButtonInteractionEvent event = buttonEvent(button.getCustomId());

        assertDoesNotThrow(() -> buttons.handle(event));
        verify(event).reply(ERROR);
    }

    @Test
    void customMessages_areUsed() {
        buttons.messages(new InteractionMessages("Trop tard.", "Oups."));
        ButtonInteractionEvent event = buttonEvent("unknown");

        buttons.handle(event);

        verify(event).reply("Trop tard.");
    }

    @Test
    void unregister_removesHandler() {
        Button button = buttons.register("gone", event -> fail("should not run")).primary("Gone");

        assertTrue(buttons.unregister("gone"));
        ButtonInteractionEvent event = buttonEvent(button.getCustomId());
        buttons.handle(event);

        verify(event).reply(EXPIRED);
        assertFalse(buttons.unregister("gone"));
    }

    @Test
    void register_rejectsInvalidBaseIds() {
        assertThrows(IllegalArgumentException.class, () -> buttons.register("a::b", e -> {}));
        assertThrows(IllegalArgumentException.class, () -> buttons.register("  ", e -> {}));
        assertThrows(IllegalArgumentException.class, () -> buttons.register("x".repeat(101), e -> {}));
    }

    @Test
    void factory_rejectsIdsOverDiscordLimit() {
        ButtonFactory factory = buttons.register("long", (e, d) -> {});

        assertThrows(IllegalArgumentException.class, () -> factory.primary("Too long", "y".repeat(100)));
    }

    @Test
    void asListener_returnsSameInstance() {
        assertSame(buttons.asListener(), buttons.asListener());
    }

    private void clickConcurrently(List<ButtonInteractionEvent> events) throws InterruptedException {
        fr.traqueur.clicky.Mocks.concurrently(events.stream().<Runnable>map(e -> () -> buttons.handle(e)).toList());
    }
}
