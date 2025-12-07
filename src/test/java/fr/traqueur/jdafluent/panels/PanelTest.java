package fr.traqueur.jdafluent.panels;

import fr.traqueur.jdafluent.Choice;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.components.buttons.ButtonStyle;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PanelTest {

    @Test
    void toButtons_createsCorrectButtons() {
        List<Choice<String>> choices = List.of(
                Choice.of("Option A", "a"),
                Choice.of("Option B", "b")
        );

        Panel<String> panel = new Panel<>("test-panel", choices, s -> s);
        List<Button> buttons = panel.toButtons();

        assertEquals(2, buttons.size());
        assertEquals("test-panel::a", buttons.get(0).getCustomId());
        assertEquals("Option A", buttons.get(0).getLabel());
        assertEquals("test-panel::b", buttons.get(1).getCustomId());
        assertEquals("Option B", buttons.get(1).getLabel());
    }

    @Test
    void toButtons_withEmoji_includesEmoji() {
        List<Choice<String>> choices = List.of(
                Choice.of("🎫", "Support", "support")
        );

        Panel<String> panel = new Panel<>("ticket", choices, s -> s);
        List<Button> buttons = panel.toButtons();

        assertEquals(1, buttons.size());
        assertNotNull(buttons.get(0).getEmoji());
        assertEquals("🎫", buttons.get(0).getEmoji().getName());
        assertEquals("Support", buttons.get(0).getLabel());
    }

    @Test
    void toButtons_withCustomStyle_usesCorrectStyle() {
        List<Choice<String>> choices = List.of(
                Choice.danger("Delete", "delete"),
                Choice.success("Confirm", "confirm")
        );

        Panel<String> panel = new Panel<>("actions", choices, s -> s);
        List<Button> buttons = panel.toButtons();

        assertEquals(ButtonStyle.DANGER, buttons.get(0).getStyle());
        assertEquals(ButtonStyle.SUCCESS, buttons.get(1).getStyle());
    }

    @Test
    void toButtons_withEnumSerializer_encodesCorrectly() {
        List<Choice<TestEnum>> choices = List.of(
                Choice.of("Option A", TestEnum.OPTION_A),
                Choice.of("Option B", TestEnum.OPTION_B)
        );

        Panel<TestEnum> panel = new Panel<>("enum-panel", choices, Enum::name);
        List<Button> buttons = panel.toButtons();

        assertEquals("enum-panel::OPTION_A", buttons.get(0).getCustomId());
        assertEquals("enum-panel::OPTION_B", buttons.get(1).getCustomId());
    }

    @Test
    void toActionRow_returnsSingleRow() {
        List<Choice<String>> choices = List.of(
                Choice.of("A", "a"),
                Choice.of("B", "b")
        );

        Panel<String> panel = new Panel<>("test", choices, s -> s);
        ActionRow row = panel.toActionRow();

        assertEquals(2, row.getComponents().size());
    }

    @Test
    void toActionRows_splitsIntoRowsOfFive() {
        List<Choice<Integer>> choices = List.of(
                Choice.of("1", 1),
                Choice.of("2", 2),
                Choice.of("3", 3),
                Choice.of("4", 4),
                Choice.of("5", 5),
                Choice.of("6", 6),
                Choice.of("7", 7)
        );

        Panel<Integer> panel = new Panel<>("numbers", choices, String::valueOf);
        List<ActionRow> rows = panel.toActionRows();

        assertEquals(2, rows.size());
        assertEquals(5, rows.get(0).getComponents().size());
        assertEquals(2, rows.get(1).getComponents().size());
    }

    @Test
    void handlerId_returnsCorrectId() {
        Panel<String> panel = new Panel<>("my-handler", List.of(), s -> s);

        assertEquals("my-handler", panel.handlerId());
    }

    enum TestEnum {
        OPTION_A, OPTION_B
    }
}