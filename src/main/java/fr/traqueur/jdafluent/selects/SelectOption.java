package fr.traqueur.jdafluent.selects;

import net.dv8tion.jda.api.entities.emoji.Emoji;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Represents an option in a select menu.
 *
 * @param <T> the type of value this option represents
 */
public record SelectOption<T>(
        @NotNull String label,
        @Nullable String description,
        @Nullable String emoji,
        @NotNull T value,
        boolean isDefault
) {

    @NotNull
    public static <T> SelectOption<T> of(@NotNull String label, @NotNull T value) {
        return new SelectOption<>(label, null, null, value, false);
    }

    @NotNull
    public static <T> SelectOption<T> withEmoji(@NotNull String emoji, @NotNull String label, @NotNull T value) {
        return new SelectOption<>(label, null, emoji, value, false);
    }

    @NotNull
    public static <T> SelectOption<T> withDescription(@NotNull String label, @NotNull String description, @NotNull T value) {
        return new SelectOption<>(label, description, null, value, false);
    }

    @NotNull
    public static <T> SelectOption<T> full(@NotNull String emoji, @NotNull String label, @NotNull String description, @NotNull T value) {
        return new SelectOption<>(label, description, emoji, value, false);
    }

    @NotNull
    public SelectOption<T> defaultSelected(boolean isDefault) {
        return new SelectOption<>(label, description, emoji, value, isDefault);
    }

    @NotNull
    public SelectOption<T> asDefault() {
        return defaultSelected(true);
    }

    @NotNull
    public SelectOption<T> description(@NotNull String description) {
        return new SelectOption<>(label, description, emoji, value, isDefault);
    }

    @NotNull
    public SelectOption<T> emoji(@NotNull String emoji) {
        return new SelectOption<>(label, description, emoji, value, isDefault);
    }

    @Nullable
    public Emoji getEmoji() {
        return emoji != null ? Emoji.fromUnicode(emoji) : null;
    }
}