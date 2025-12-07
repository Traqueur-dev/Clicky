package fr.traqueur.jdafluent;

import fr.traqueur.jdafluent.buttons.Buttons;
import fr.traqueur.jdafluent.dialogs.Dialogs;
import fr.traqueur.jdafluent.modals.Modals;
import fr.traqueur.jdafluent.panels.Panels;
import fr.traqueur.jdafluent.selects.Selects;
import fr.traqueur.jdafluent.awaiters.Awaiters;
import net.dv8tion.jda.api.JDA;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JDAFluentTest {

    private JDA jda;
    private JDAFluent fluent;

    @BeforeEach
    void setUp() {
        jda = mock(JDA.class);
        fluent = new JDAFluent(jda);
    }

    @AfterEach
    void tearDown() {
        fluent.shutdown();
    }

    @Test
    void constructor_registersListener() {
        verify(jda).addEventListener(any());
    }

    @Test
    void jda_returnsInstance() {
        assertSame(jda, fluent.jda());
    }

    @Test
    void buttons_returnsNonNull() {
        Buttons buttons = fluent.buttons();
        assertNotNull(buttons);
    }

    @Test
    void dialogs_returnsNonNull() {
        Dialogs dialogs = fluent.dialogs();
        assertNotNull(dialogs);
    }

    @Test
    void panels_returnsNonNull() {
        Panels panels = fluent.panels();
        assertNotNull(panels);
    }

    @Test
    void modals_returnsNonNull() {
        Modals modals = fluent.modals();
        assertNotNull(modals);
    }

    @Test
    void selects_returnsNonNull() {
        Selects selects = fluent.selects();
        assertNotNull(selects);
    }

    @Test
    void awaiters_returnsNonNull() {
        Awaiters awaiters = fluent.awaiters();
        assertNotNull(awaiters);
    }

    @Test
    void buttons_returnsSameInstance() {
        Buttons first = fluent.buttons();
        Buttons second = fluent.buttons();
        assertSame(first, second);
    }

    @Test
    void dialogs_returnsSameInstance() {
        Dialogs first = fluent.dialogs();
        Dialogs second = fluent.dialogs();
        assertSame(first, second);
    }

    @Test
    void panels_returnsSameInstance() {
        Panels first = fluent.panels();
        Panels second = fluent.panels();
        assertSame(first, second);
    }

    @Test
    void modals_returnsSameInstance() {
        Modals first = fluent.modals();
        Modals second = fluent.modals();
        assertSame(first, second);
    }

    @Test
    void selects_returnsSameInstance() {
        Selects first = fluent.selects();
        Selects second = fluent.selects();
        assertSame(first, second);
    }

    @Test
    void awaiters_returnsSameInstance() {
        Awaiters first = fluent.awaiters();
        Awaiters second = fluent.awaiters();
        assertSame(first, second);
    }

    @Test
    void asListener_returnsNonNull() {
        assertNotNull(fluent.asListener());
    }
}