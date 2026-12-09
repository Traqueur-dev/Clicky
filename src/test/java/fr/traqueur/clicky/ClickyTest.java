package fr.traqueur.clicky;

import fr.traqueur.clicky.buttons.Buttons;
import fr.traqueur.clicky.dialogs.Dialogs;
import fr.traqueur.clicky.modals.Modals;
import fr.traqueur.clicky.panels.Panels;
import fr.traqueur.clicky.selects.Selects;
import fr.traqueur.clicky.awaiters.Awaiters;
import net.dv8tion.jda.api.JDA;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ClickyTest {

    private JDA jda;
    private Clicky clicky;

    @BeforeEach
    void setUp() {
        jda = mock(JDA.class);
        clicky = new Clicky(jda);
    }

    @AfterEach
    void tearDown() {
        clicky.shutdown();
    }

    @Test
    void constructor_registersListener() {
        verify(jda).addEventListener(any());
    }

    @Test
    void jda_returnsInstance() {
        assertSame(jda, clicky.jda());
    }

    @Test
    void buttons_returnsNonNull() {
        Buttons buttons = clicky.buttons();
        assertNotNull(buttons);
    }

    @Test
    void dialogs_returnsNonNull() {
        Dialogs dialogs = clicky.dialogs();
        assertNotNull(dialogs);
    }

    @Test
    void panels_returnsNonNull() {
        Panels panels = clicky.panels();
        assertNotNull(panels);
    }

    @Test
    void modals_returnsNonNull() {
        Modals modals = clicky.modals();
        assertNotNull(modals);
    }

    @Test
    void selects_returnsNonNull() {
        Selects selects = clicky.selects();
        assertNotNull(selects);
    }

    @Test
    void awaiters_returnsNonNull() {
        Awaiters awaiters = clicky.awaiters();
        assertNotNull(awaiters);
    }

    @Test
    void buttons_returnsSameInstance() {
        Buttons first = clicky.buttons();
        Buttons second = clicky.buttons();
        assertSame(first, second);
    }

    @Test
    void dialogs_returnsSameInstance() {
        Dialogs first = clicky.dialogs();
        Dialogs second = clicky.dialogs();
        assertSame(first, second);
    }

    @Test
    void panels_returnsSameInstance() {
        Panels first = clicky.panels();
        Panels second = clicky.panels();
        assertSame(first, second);
    }

    @Test
    void modals_returnsSameInstance() {
        Modals first = clicky.modals();
        Modals second = clicky.modals();
        assertSame(first, second);
    }

    @Test
    void selects_returnsSameInstance() {
        Selects first = clicky.selects();
        Selects second = clicky.selects();
        assertSame(first, second);
    }

    @Test
    void awaiters_returnsSameInstance() {
        Awaiters first = clicky.awaiters();
        Awaiters second = clicky.awaiters();
        assertSame(first, second);
    }

    @Test
    void asListener_returnsNonNull() {
        assertNotNull(clicky.asListener());
    }

    @Test
    void asListener_isTheRegisteredInstance() {
        assertSame(clicky.asListener(), clicky.asListener());
        verify(jda).addEventListener(clicky.asListener());
    }

    @Test
    void shutdown_removesListenerFromJda() {
        clicky.shutdown();

        verify(jda).removeEventListener(clicky.asListener());
    }

    @Test
    void messages_returnsSameInstanceForChaining() {
        assertSame(clicky, clicky.messages(InteractionMessages.defaults()));
    }
}
