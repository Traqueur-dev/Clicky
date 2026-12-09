package fr.traqueur.clicky.selects;

import fr.traqueur.clicky.InteractionMessages;
import fr.traqueur.clicky.Mocks;
import net.dv8tion.jda.api.events.interaction.component.StringSelectInteractionEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SelectsTest {

    enum Role { GAMER, ARTIST }

    private Selects selects;

    @BeforeEach
    void setUp() {
        selects = new Selects();
    }

    private static StringSelectInteractionEvent select(String menuId, String... values) {
        StringSelectInteractionEvent event = mock(StringSelectInteractionEvent.class);
        when(event.getComponentId()).thenReturn(menuId);
        when(event.getValues()).thenReturn(List.of(values));
        Mocks.stubReply(event);
        return event;
    }

    @Test
    void handle_deserializesValues() {
        AtomicReference<List<Role>> chosen = new AtomicReference<>();
        selects.<Role>create("roles", ctx -> chosen.set(ctx.values()))
                .codec(Role::name, Role::valueOf)
                .multiple()
                .fromEnum(Role.class, Role::name)
                .build();

        selects.handle(select("roles", "ARTIST", "GAMER"));

        assertEquals(List.of(Role.ARTIST, Role.GAMER), chosen.get());
    }

    @Test
    void handle_unknownMenu_answersExpired() {
        StringSelectInteractionEvent event = select("unknown", "x");

        selects.handle(event);

        verify(event).reply(InteractionMessages.defaults().expired());
    }

    @Test
    void handle_badValue_answersError() {
        selects.<Role>create("roles", ctx -> {})
                .codec(Role::name, Role::valueOf)
                .fromEnum(Role.class, Role::name)
                .build();
        StringSelectInteractionEvent event = select("roles", "NOT_A_ROLE");

        assertDoesNotThrow(() -> selects.handle(event));
        verify(event).reply(InteractionMessages.defaults().error());
    }

    @Test
    void build_rejectsMoreThan25Options() {
        SelectMenuBuilder<Integer> builder = selects.<Integer>create("many", ctx -> {})
                .codec(String::valueOf, Integer::valueOf);
        for (int i = 0; i < 26; i++) {
            builder.option("Option " + i, i);
        }

        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    void build_rejectsInvalidRange() {
        SelectMenuBuilder<String> builder = selects.<String>create("range", ctx -> {})
                .codec(s -> s, s -> s)
                .range(2, 1)
                .option("A", "a")
                .option("B", "b");

        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    void fromEnum_rejectsNonEnumClass() {
        SelectMenuBuilder<String> builder = selects.<String>create("bad", ctx -> {}).codec(s -> s, s -> s);

        assertThrows(IllegalArgumentException.class, () -> builder.fromEnum(String.class, s -> s));
    }

    @Test
    void builtMenu_optionsAreImmutable() {
        SelectMenuBuilder.BuiltSelectMenu<String> menu = selects.<String>create("immutable", ctx -> {})
                .codec(s -> s, s -> s)
                .option("A", "a")
                .build();

        assertThrows(UnsupportedOperationException.class, () -> menu.options().add(SelectOption.of("B", "b")));
    }

    @Test
    void customEmoji_isAccepted() {
        SelectOption<String> option = SelectOption.withEmoji("<:clicky:123456789012345678>", "Custom", "c");

        assertEquals("clicky", option.getEmoji().getName());
    }
}
