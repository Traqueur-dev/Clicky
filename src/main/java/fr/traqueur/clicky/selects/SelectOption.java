package fr.traqueur.clicky.selects;

import net.dv8tion.jda.api.entities.emoji.Emoji;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Represents an option in a select menu.
 * <p>
 * Provides a type-safe way to define select menu options with labels, descriptions,
 * emojis, and associated values. Options can be created with various factory methods
 * and modified using fluent builder-style methods.
 * <p>
 * Example usage:
 * <pre>{@code
 * // Simple option
 * SelectOption<String> option1 = SelectOption.of("Option 1", "value1");
 *
 * // Option with emoji
 * SelectOption<String> option2 = SelectOption.withEmoji("✨", "Option 2", "value2");
 *
 * // Option with description
 * SelectOption<String> option3 = SelectOption.withDescription("Option 3",
 *     "This is a detailed description", "value3");
 *
 * // Full option with all properties
 * SelectOption<String> option4 = SelectOption.full("🎯", "Option 4",
 *     "Complete option", "value4")
 *     .asDefault();
 * }</pre>
 *
 * @param <T>         the type of value this option represents
 * @param label       the display label for this option
 * @param description the optional description shown below the label
 * @param emoji       the optional emoji displayed with this option
 * @param value       the typed value associated with this option
 * @param isDefault   whether this option should be selected by default
 */
public record SelectOption<T>(
        @NotNull String label,
        @Nullable String description,
        @Nullable String emoji,
        @NotNull T value,
        boolean isDefault
) {

    /**
     * Validates the option.
     *
     * @param label       the display label for this option
     * @param description the optional description shown below the label
     * @param emoji       the optional emoji displayed with this option
     * @param value       the typed value associated with this option
     * @param isDefault   whether this option should be selected by default
     * @throws IllegalArgumentException if the label is blank
     */
    public SelectOption {
        if (label.isBlank()) {
            throw new IllegalArgumentException("Select option label must not be blank");
        }
    }

    /**
     * Convert to the JDA select option, using the given serialized value.
     *
     * @param serializedValue the value sent back by Discord when this option is selected
     * @return the JDA option
     */
    @NotNull
    public net.dv8tion.jda.api.components.selections.SelectOption toJda(@NotNull String serializedValue) {
        net.dv8tion.jda.api.components.selections.SelectOption option =
                net.dv8tion.jda.api.components.selections.SelectOption.of(label, serializedValue)
                        .withDefault(isDefault);
        if (description != null) {
            option = option.withDescription(description);
        }
        Emoji parsed = getEmoji();
        if (parsed != null) {
            option = option.withEmoji(parsed);
        }
        return option;
    }

    /**
     * Create a simple select option with just a label and value.
     *
     * @param <T>   the type of value
     * @param label the display label
     * @param value the associated value
     * @return a new select option
     */
    @NotNull
    public static <T> SelectOption<T> of(@NotNull String label, @NotNull T value) {
        return new SelectOption<>(label, null, null, value, false);
    }

    /**
     * Create a select option with emoji, label, and value.
     *
     * @param <T>   the type of value
     * @param emoji the emoji to display
     * @param label the display label
     * @param value the associated value
     * @return a new select option with emoji
     */
    @NotNull
    public static <T> SelectOption<T> withEmoji(@NotNull String emoji, @NotNull String label, @NotNull T value) {
        return new SelectOption<>(label, null, emoji, value, false);
    }

    /**
     * Create a select option with label, description, and value.
     *
     * @param <T>         the type of value
     * @param label       the display label
     * @param description the description shown below the label
     * @param value       the associated value
     * @return a new select option with description
     */
    @NotNull
    public static <T> SelectOption<T> withDescription(@NotNull String label, @NotNull String description, @NotNull T value) {
        return new SelectOption<>(label, description, null, value, false);
    }

    /**
     * Create a select option with all properties.
     *
     * @param <T>         the type of value
     * @param emoji       the emoji to display
     * @param label       the display label
     * @param description the description shown below the label
     * @param value       the associated value
     * @return a new select option with all properties
     */
    @NotNull
    public static <T> SelectOption<T> full(@NotNull String emoji, @NotNull String label, @NotNull String description, @NotNull T value) {
        return new SelectOption<>(label, description, emoji, value, false);
    }

    /**
     * Set whether this option should be selected by default.
     *
     * @param isDefault true to make this the default selection
     * @return a new select option with the default flag updated
     */
    @NotNull
    public SelectOption<T> defaultSelected(boolean isDefault) {
        return new SelectOption<>(label, description, emoji, value, isDefault);
    }

    /**
     * Mark this option as the default selection.
     *
     * @return a new select option marked as default
     */
    @NotNull
    public SelectOption<T> asDefault() {
        return defaultSelected(true);
    }

    /**
     * Add or update the description for this option.
     *
     * @param description the description to set
     * @return a new select option with the description updated
     */
    @NotNull
    public SelectOption<T> description(@NotNull String description) {
        return new SelectOption<>(label, description, emoji, value, isDefault);
    }

    /**
     * Add or update the emoji for this option.
     *
     * @param emoji the emoji to set
     * @return a new select option with the emoji updated
     */
    @NotNull
    public SelectOption<T> emoji(@NotNull String emoji) {
        return new SelectOption<>(label, description, emoji, value, isDefault);
    }

    /**
     * Get the emoji as a JDA Emoji object.
     *
     * @return the Emoji object, or null if no emoji is set
     */
    @Nullable
    public Emoji getEmoji() {
        return emoji != null ? Emoji.fromFormatted(emoji) : null;
    }
}