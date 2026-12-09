package fr.traqueur.clicky;

import net.dv8tion.jda.api.components.buttons.ButtonStyle;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Represents a choice in dialogs or panels.
 *
 * @param <T> the type of value this choice represents
 * @param emoji the emoji shown on the button: a Unicode emoji or a custom one ({@code <:name:id>}), or null
 * @param label the label display on the button
 * @param style the style use for the button
 * @param value the value associated with the choice
 */
public record Choice<T>(
        @NotNull ButtonStyle style,
        @Nullable String emoji,
        @NotNull String label,
        @NotNull T value
) {

    /**
     * Validates the choice.
     *
     * @param style the style use for the button
     * @param emoji the emoji shown on the button, or null
     * @param label the label display on the button
     * @param value the value associated with the choice
     * @throws IllegalArgumentException if the label is blank
     */
    public Choice {
        if (label.isBlank()) {
            throw new IllegalArgumentException("Choice label must not be blank");
        }
    }

    /**
     * Get the full label (emoji + label if emoji present).
     * @return construction with emoji and label
     */
    @NotNull
    public String fullLabel() {
        return emoji != null ? emoji + " " + label : label;
    }

    /**
     * Create a primary choice with just a label.
     *
     * @param <T> the type of value
     * @param label the display label
     * @param value the associated value
     * @return a new primary choice
     */
    @NotNull
    public static <T> Choice<T> of(@NotNull String label, @NotNull T value) {
        return new Choice<>(ButtonStyle.PRIMARY, null, label, value);
    }

    /**
     * Create a primary choice with emoji and label.
     *
     * @param <T> the type of value
     * @param emoji the emoji to display
     * @param label the display label
     * @param value the associated value
     * @return a new primary choice with emoji
     */
    @NotNull
    public static <T> Choice<T> of(@NotNull String emoji, @NotNull String label, @NotNull T value) {
        return new Choice<>(ButtonStyle.PRIMARY, emoji, label, value);
    }

    /**
     * Create a primary style choice.
     *
     * @param <T> the type of value
     * @param label the display label
     * @param value the associated value
     * @return a new primary choice
     */
    @NotNull
    public static <T> Choice<T> primary(@NotNull String label, @NotNull T value) {
        return new Choice<>(ButtonStyle.PRIMARY, null, label, value);
    }

    /**
     * Create a primary style choice with emoji.
     *
     * @param <T> the type of value
     * @param emoji the emoji to display
     * @param label the display label
     * @param value the associated value
     * @return a new primary choice with emoji
     */
    @NotNull
    public static <T> Choice<T> primary(@NotNull String emoji, @NotNull String label, @NotNull T value) {
        return new Choice<>(ButtonStyle.PRIMARY, emoji, label, value);
    }

    /**
     * Create a secondary style choice.
     *
     * @param <T> the type of value
     * @param label the display label
     * @param value the associated value
     * @return a new secondary choice
     */
    @NotNull
    public static <T> Choice<T> secondary(@NotNull String label, @NotNull T value) {
        return new Choice<>(ButtonStyle.SECONDARY, null, label, value);
    }

    /**
     * Create a secondary style choice with emoji.
     *
     * @param <T> the type of value
     * @param emoji the emoji to display
     * @param label the display label
     * @param value the associated value
     * @return a new secondary choice with emoji
     */
    @NotNull
    public static <T> Choice<T> secondary(@NotNull String emoji, @NotNull String label, @NotNull T value) {
        return new Choice<>(ButtonStyle.SECONDARY, emoji, label, value);
    }

    /**
     * Create a success style choice.
     *
     * @param <T> the type of value
     * @param label the display label
     * @param value the associated value
     * @return a new success choice
     */
    @NotNull
    public static <T> Choice<T> success(@NotNull String label, @NotNull T value) {
        return new Choice<>(ButtonStyle.SUCCESS, null, label, value);
    }

    /**
     * Create a success style choice with emoji.
     *
     * @param <T> the type of value
     * @param emoji the emoji to display
     * @param label the display label
     * @param value the associated value
     * @return a new success choice with emoji
     */
    @NotNull
    public static <T> Choice<T> success(@NotNull String emoji, @NotNull String label, @NotNull T value) {
        return new Choice<>(ButtonStyle.SUCCESS, emoji, label, value);
    }

    /**
     * Create a danger style choice.
     *
     * @param <T> the type of value
     * @param label the display label
     * @param value the associated value
     * @return a new danger choice
     */
    @NotNull
    public static <T> Choice<T> danger(@NotNull String label, @NotNull T value) {
        return new Choice<>(ButtonStyle.DANGER, null, label, value);
    }

    /**
     * Create a danger style choice with emoji.
     *
     * @param <T> the type of value
     * @param emoji the emoji to display
     * @param label the display label
     * @param value the associated value
     * @return a new danger choice with emoji
     */
    @NotNull
    public static <T> Choice<T> danger(@NotNull String emoji, @NotNull String label, @NotNull T value) {
        return new Choice<>(ButtonStyle.DANGER, emoji, label, value);
    }
}