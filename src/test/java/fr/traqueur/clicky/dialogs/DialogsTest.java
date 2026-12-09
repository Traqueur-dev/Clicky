package fr.traqueur.clicky.dialogs;

import fr.traqueur.clicky.Choice;
import fr.traqueur.clicky.buttons.Buttons;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static fr.traqueur.clicky.Mocks.buttonEvent;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;

class DialogsTest {

    enum Difficulty { EASY, NORMAL, HARD }

    private Buttons buttons;
    private Dialogs dialogs;

    @BeforeEach
    void setUp() {
        buttons = new Buttons();
        dialogs = new Dialogs(buttons);
    }

    @AfterEach
    void tearDown() {
        buttons.shutdown();
    }

    private static List<Button> buttonsOf(ActionRow row) {
        return row.getComponents().stream().map(c -> c.asButton()).toList();
    }

    @Test
    void confirm_usesEnglishDefaults() {
        List<Button> row = buttonsOf(dialogs.confirm("Yes", Duration.ofMinutes(1), e -> {}));

        assertEquals("Yes", row.get(0).getLabel());
        assertEquals("Cancel", row.get(1).getLabel());

        ButtonInteractionEvent cancel = buttonEvent(row.get(1).getCustomId());
        buttons.handle(cancel);
        verify(cancel).editMessage("Cancelled.");
    }

    @Test
    void texts_canBeCustomised() {
        dialogs.texts(new DialogTexts("Annuler", "Annulé.", "Sûr ?", "Oui, supprimer", "Non"));
        List<Button> row = buttonsOf(dialogs.confirm("Oui", Duration.ofMinutes(1), e -> {}));

        assertEquals("Annuler", row.get(1).getLabel());
        ButtonInteractionEvent cancel = buttonEvent(row.get(1).getCustomId());
        buttons.handle(cancel);
        verify(cancel).editMessage("Annulé.");
    }

    @Test
    void dangerConfirm_showsConfiguredWarning() {
        List<Button> row = buttonsOf(dialogs.dangerConfirm("Delete", Duration.ofMinutes(1), e -> {}));
        ButtonInteractionEvent first = buttonEvent(row.get(0).getCustomId());

        buttons.handle(first);

        verify(first).editMessage(DialogTexts.defaults().dangerWarning());
    }

    @Test
    void dialogTexts_rejectBlankValues() {
        assertThrows(IllegalArgumentException.class, () -> new DialogTexts("", "a", "b", "c", "d"));
    }

    @Test
    void choices_passTypedValueToHandler() {
        AtomicReference<Difficulty> chosen = new AtomicReference<>();
        List<Button> row = buttonsOf(dialogs.choices(Duration.ofMinutes(1), chosen::set,
                Choice.of("Easy", Difficulty.EASY),
                Choice.of("Hard", Difficulty.HARD)));

        buttons.handle(buttonEvent(row.get(1).getCustomId()));

        assertEquals(Difficulty.HARD, chosen.get());
    }

    @Test
    void choices_emojiIsAButtonEmoji_notPartOfTheLabel() {
        List<Button> row = buttonsOf(dialogs.choices(Duration.ofMinutes(1), (Difficulty d) -> {},
                Choice.of("🔥", "Hard", Difficulty.HARD)));

        assertEquals("Hard", row.get(0).getLabel());
        assertNotNull(row.get(0).getEmoji());
    }

    @Test
    void choices_rejectsMoreThanFiveOrNone() {
        @SuppressWarnings("unchecked")
        Choice<Integer>[] six = new Choice[6];
        for (int i = 0; i < 6; i++) {
            six[i] = Choice.of("Option " + i, i);
        }
        assertThrows(IllegalArgumentException.class, () -> dialogs.choices(Duration.ofMinutes(1), (Integer i) -> {}, six));
        assertThrows(IllegalArgumentException.class, () -> dialogs.choices(Duration.ofMinutes(1), (Integer i) -> {}));
    }

    @Test
    void choice_rejectsBlankLabel() {
        assertThrows(IllegalArgumentException.class, () -> Choice.of(" ", 1));
    }
}
