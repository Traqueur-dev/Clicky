package fr.traqueur.jdafluent;

import net.dv8tion.jda.api.components.buttons.ButtonStyle;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Represents a choice in dialogs or panels.
 *
 * @param <T> the type of value this choice represents
 * @param emoji the emoji id for the button label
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
     * Get the full label (emoji + label if emoji present).
     * @return construction with emoji and label
     */
    @NotNull
    public String fullLabel() {
        return emoji != null ? emoji + " " + label : label;
    }

    @NotNull
    public static <T> Choice<T> of(@NotNull String label, @NotNull T value) {
        return new Choice<>(ButtonStyle.PRIMARY, null, label, value);
    }

    @NotNull
    public static <T> Choice<T> of(@NotNull String emoji, @NotNull String label, @NotNull T value) {
        return new Choice<>(ButtonStyle.PRIMARY, emoji, label, value);
    }

    @NotNull
    public static <T> Choice<T> primary(@NotNull String label, @NotNull T value) {
        return new Choice<>(ButtonStyle.PRIMARY, null, label, value);
    }

    @NotNull
    public static <T> Choice<T> primary(@NotNull String emoji, @NotNull String label, @NotNull T value) {
        return new Choice<>(ButtonStyle.PRIMARY, emoji, label, value);
    }

    @NotNull
    public static <T> Choice<T> secondary(@NotNull String label, @NotNull T value) {
        return new Choice<>(ButtonStyle.SECONDARY, null, label, value);
    }

    @NotNull
    public static <T> Choice<T> secondary(@NotNull String emoji, @NotNull String label, @NotNull T value) {
        return new Choice<>(ButtonStyle.SECONDARY, emoji, label, value);
    }

    @NotNull
    public static <T> Choice<T> success(@NotNull String label, @NotNull T value) {
        return new Choice<>(ButtonStyle.SUCCESS, null, label, value);
    }

    @NotNull
    public static <T> Choice<T> success(@NotNull String emoji, @NotNull String label, @NotNull T value) {
        return new Choice<>(ButtonStyle.SUCCESS, emoji, label, value);
    }

    @NotNull
    public static <T> Choice<T> danger(@NotNull String label, @NotNull T value) {
        return new Choice<>(ButtonStyle.DANGER, null, label, value);
    }

    @NotNull
    public static <T> Choice<T> danger(@NotNull String emoji, @NotNull String label, @NotNull T value) {
        return new Choice<>(ButtonStyle.DANGER, emoji, label, value);
    }
}