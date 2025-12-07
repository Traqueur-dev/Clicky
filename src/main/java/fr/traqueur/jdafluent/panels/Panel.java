package fr.traqueur.jdafluent.panels;

import fr.traqueur.jdafluent.Choice;
import fr.traqueur.jdafluent.buttons.ButtonData;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * A built panel with its choices, ready to generate buttons.
 *
 * @param <T> the type of values in this panel
 */
public record Panel<T>(
        @NotNull String handlerId,
        @NotNull List<Choice<T>> choices,
        @NotNull Function<T, String> serializer
) {

    @NotNull
    public ActionRow toActionRow() {
        return ActionRow.of(toButtons());
    }

    @NotNull
    public List<ActionRow> toActionRows() {
        List<ActionRow> rows = new ArrayList<>();
        List<Button> buttons = toButtons();

        for (int i = 0; i < buttons.size(); i += 5) {
            int end = Math.min(i + 5, buttons.size());
            rows.add(ActionRow.of(buttons.subList(i, end)));
        }

        return rows;
    }

    @NotNull
    public List<Button> toButtons() {
        return choices.stream()
                .map(this::toButton)
                .toList();
    }

    private Button toButton(Choice<T> choice) {
        String fullId = handlerId + ButtonData.SEPARATOR + serializer.apply(choice.value());

        Button button = Button.of(choice.style(), fullId, choice.label());

        if (choice.emoji() != null) {
            button = button.withEmoji(Emoji.fromUnicode(choice.emoji()));
        }

        return button;
    }
}