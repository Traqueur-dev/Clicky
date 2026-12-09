package fr.traqueur.clicky.panels;

import fr.traqueur.clicky.InteractionMessages;
import fr.traqueur.clicky.buttons.Buttons;
import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicReference;

import static fr.traqueur.clicky.Mocks.buttonEvent;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;

class PanelsTest {

    enum Category { SUPPORT, BUG, BILLING }

    private Buttons buttons;
    private Panels panels;

    @BeforeEach
    void setUp() {
        buttons = new Buttons();
        panels = new Panels(buttons);
    }

    @AfterEach
    void tearDown() {
        buttons.shutdown();
    }

    @Test
    void click_passesDeserializedValueAndUser() {
        AtomicReference<PanelContext<Category>> received = new AtomicReference<>();
        Panel<Category> panel = panels.<Category>choices("ticket", received::set)
                .codec(Enum::name, Category::valueOf)
                .fromEnum(Category.class, Category::name)
                .build();
        Button bug = panel.toButtons().get(1);
        ButtonInteractionEvent event = buttonEvent(bug.getCustomId());

        buttons.handle(event);

        assertEquals(Category.BUG, received.get().value());
        assertSame(event, received.get().event());
    }

    @Test
    void valuesWithSeparatorOrEmpty_roundTrip() {
        AtomicReference<String> received = new AtomicReference<>();
        Panel<String> panel = panels.<String>choices("raw", ctx -> received.set(ctx.value()))
                .codec(s -> s, s -> s)
                .choice("Weird", "a::b")
                .choice("Empty", "")
                .build();

        buttons.handle(buttonEvent(panel.toButtons().get(0).getCustomId()));
        assertEquals("a::b", received.get());

        buttons.handle(buttonEvent(panel.toButtons().get(1).getCustomId()));
        assertEquals("", received.get());
    }

    @Test
    void deserializerFailure_answersError() {
        Panel<Integer> panel = panels.<Integer>choices("numbers", ctx -> {})
                .codec(i -> "not-a-number", Integer::valueOf)
                .choice("One", 1)
                .build();
        ButtonInteractionEvent event = buttonEvent(panel.toButtons().get(0).getCustomId());

        buttons.handle(event);

        verify(event).reply(InteractionMessages.defaults().error());
    }

    @Test
    void toActionRow_rejectsMoreThanFiveButtons() {
        PanelBuilder<Integer> builder = panels.<Integer>choices("six", ctx -> {}).codec(String::valueOf, Integer::valueOf);
        for (int i = 0; i < 6; i++) {
            builder.choice("Option " + i, i);
        }
        Panel<Integer> panel = builder.build();

        assertThrows(IllegalArgumentException.class, panel::toActionRow);
        assertEquals(2, panel.toActionRows().size());
    }

    @Test
    void build_rejectsMoreThan25Choices() {
        PanelBuilder<Integer> builder = panels.<Integer>choices("many", ctx -> {}).codec(String::valueOf, Integer::valueOf);
        for (int i = 0; i < 26; i++) {
            builder.choice("Option " + i, i);
        }

        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    void build_rejectsEmptyPanel() {
        assertThrows(IllegalStateException.class,
                () -> panels.<String>choices("empty", ctx -> {}).codec(s -> s, s -> s).build());
    }

    @Test
    void build_rejectsTooLongIds() {
        PanelBuilder<String> builder = panels.<String>choices("long", ctx -> {})
                .codec(s -> s, s -> s)
                .choice("Long", "v".repeat(100));

        assertThrows(IllegalArgumentException.class, builder::build);
    }
}
