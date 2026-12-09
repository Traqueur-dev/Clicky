package fr.traqueur.clicky.panels;

import fr.traqueur.clicky.Choice;
import fr.traqueur.clicky.buttons.ButtonData;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * A built panel with its choices, ready to generate buttons.
 * <p>
 * Represents a configured panel that can be converted into Discord button components.
 * Panels are created using {@link PanelBuilder} and provide type-safe value handling
 * through serialization and deserialization.
 * <p>
 * Example usage:
 * <pre>{@code
 * Panel<GameMode> panel = panels.<GameMode>choices("mode_select", ctx -> {
 *     // Handle selection
 *     ctx.reply("You selected: " + ctx.value());
 * })
 * .codec(GameMode::name, GameMode::valueOf)
 * .choice("Creative", GameMode.CREATIVE)
 * .choice("Survival", GameMode.SURVIVAL)
 * .build();
 *
 * // Use in a message
 * channel.sendMessage("Choose game mode:")
 *     .setComponents(panel.toActionRows())
 *     .queue();
 * }</pre>
 *
 * @param <T>        the type of values in this panel
 * @param handlerId  the unique identifier for the panel's click handler
 * @param choices    the list of choices available in this panel
 * @param serializer the function to convert values to strings for component IDs
 */
public record Panel<T>(
        @NotNull String handlerId,
        @NotNull List<Choice<T>> choices,
        @NotNull Function<T, String> serializer
) {

    /**
     * Maximum buttons per action row.
     */
    public static final int BUTTONS_PER_ROW = 5;

    /**
     * Maximum buttons in a message: 5 action rows of 5 buttons.
     */
    public static final int MAX_BUTTONS = 25;

    /**
     * Convert all buttons into a single action row.
     * <p>
     * Note: Discord limits action rows to 5 buttons maximum. If this panel has more
     * than 5 choices, use {@link #toActionRows()} instead.
     *
     * @return an action row containing all buttons
     * @throws IllegalArgumentException if there are more than 5 buttons
     */
    @NotNull
    public ActionRow toActionRow() {
        if (choices.size() > BUTTONS_PER_ROW) {
            throw new IllegalArgumentException("An action row holds at most " + BUTTONS_PER_ROW
                    + " buttons, this panel has " + choices.size() + ": use toActionRows()");
        }
        return ActionRow.of(toButtons());
    }

    /**
     * Convert buttons into multiple action rows (5 buttons per row).
     * <p>
     * Automatically splits buttons across multiple rows to respect Discord's
     * 5-button-per-row limit.
     *
     * @return a list of action rows, each containing up to 5 buttons
     */
    @NotNull
    public List<ActionRow> toActionRows() {
        List<ActionRow> rows = new ArrayList<>();
        List<Button> buttons = toButtons();

        for (int i = 0; i < buttons.size(); i += BUTTONS_PER_ROW) {
            int end = Math.min(i + BUTTONS_PER_ROW, buttons.size());
            rows.add(ActionRow.of(buttons.subList(i, end)));
        }

        return rows;
    }

    /**
     * Convert all choices into button components.
     *
     * @return a list of buttons representing all choices in this panel
     */
    @NotNull
    public List<Button> toButtons() {
        return choices.stream()
                .map(this::toButton)
                .toList();
    }

    private Button toButton(Choice<T> choice) {
        String fullId = ButtonData.checkLength(
                handlerId + ButtonData.SEPARATOR + ButtonData.encode(serializer.apply(choice.value())));

        Button button = Button.of(choice.style(), fullId, choice.label());

        if (choice.emoji() != null) {
            button = button.withEmoji(Emoji.fromFormatted(choice.emoji()));
        }

        return button;
    }
}