package fr.traqueur.jdafluent.buttons;

import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Parsed data from a button/component ID.
 * IDs follow the format: baseId::data1::data2::...
 */
public record ButtonData(String[] parts) {

    public static final String SEPARATOR = "::";
    private static final ButtonData EMPTY = new ButtonData(new String[0]);

    @NotNull
    public static ButtonData parse(@NotNull String raw) {
        if (raw.isEmpty()) {
            return EMPTY;
        }
        return new ButtonData(raw.split(SEPARATOR));
    }

    @NotNull
    public static String encode(@NotNull Object... values) {
        return Arrays.stream(values)
                .map(String::valueOf)
                .collect(Collectors.joining(SEPARATOR));
    }

    @NotNull
    public static ButtonData empty() {
        return EMPTY;
    }

    public boolean isEmpty() {
        return parts.length == 0;
    }

    public int size() {
        return parts.length;
    }

    @NotNull
    public String get(int index) {
        return parts[index];
    }

    public long getLong(int index) {
        return Long.parseLong(parts[index]);
    }

    public int getInt(int index) {
        return Integer.parseInt(parts[index]);
    }

    public boolean getBoolean(int index) {
        return Boolean.parseBoolean(parts[index]);
    }

    @NotNull
    public <T extends Enum<T>> T getEnum(int index, @NotNull Class<T> enumClass) {
        return Enum.valueOf(enumClass, parts[index]);
    }
}