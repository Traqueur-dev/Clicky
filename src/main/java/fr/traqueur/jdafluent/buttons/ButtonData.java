package fr.traqueur.jdafluent.buttons;

import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Parsed data from a button/component ID.
 * <p>
 * Component IDs in Discord can carry additional data by encoding values separated
 * by a delimiter. This class provides utilities to parse and encode such data.
 * <p>
 * IDs follow the format: baseId::data1::data2::...
 * <p>
 * Example usage:
 * <pre>{@code
 * // Encoding data into an ID
 * String buttonId = ButtonData.encode("delete", userId, itemId);
 * // Results in: "delete::123456::789"
 *
 * // Parsing data from an ID
 * ButtonData data = ButtonData.parse(event.getComponentId());
 * String action = data.get(0);      // "delete"
 * long userId = data.getLong(1);    // 123456
 * long itemId = data.getLong(2);    // 789
 * }</pre>
 *
 * @param parts the parsed parts of the component ID
 */
public record ButtonData(String[] parts) {

    /**
     * The separator used to delimit data parts in component IDs.
     */
    public static final String SEPARATOR = "::";
    private static final ButtonData EMPTY = new ButtonData(new String[0]);

    /**
     * Parse a raw component ID into ButtonData.
     *
     * @param raw the raw component ID string
     * @return the parsed ButtonData, or empty if the input is empty
     */
    @NotNull
    public static ButtonData parse(@NotNull String raw) {
        if (raw.isEmpty()) {
            return EMPTY;
        }
        return new ButtonData(raw.split(SEPARATOR));
    }

    /**
     * Encode multiple values into a component ID string.
     *
     * @param values the values to encode (will be converted to strings)
     * @return the encoded component ID string
     */
    @NotNull
    public static String encode(@NotNull Object... values) {
        return Arrays.stream(values)
                .map(String::valueOf)
                .collect(Collectors.joining(SEPARATOR));
    }

    /**
     * Get an empty ButtonData instance.
     *
     * @return an empty ButtonData with no parts
     */
    @NotNull
    public static ButtonData empty() {
        return EMPTY;
    }

    /**
     * Check if this ButtonData contains no parts.
     *
     * @return true if there are no parts, false otherwise
     */
    public boolean isEmpty() {
        return parts.length == 0;
    }

    /**
     * Get the number of parts in this ButtonData.
     *
     * @return the number of parts
     */
    public int size() {
        return parts.length;
    }

    /**
     * Get a part as a string at the specified index.
     *
     * @param index the index of the part to retrieve
     * @return the part at the specified index
     * @throws ArrayIndexOutOfBoundsException if the index is out of bounds
     */
    @NotNull
    public String get(int index) {
        return parts[index];
    }

    /**
     * Get a part as a long at the specified index.
     *
     * @param index the index of the part to retrieve
     * @return the part parsed as a long
     * @throws ArrayIndexOutOfBoundsException if the index is out of bounds
     * @throws NumberFormatException if the part cannot be parsed as a long
     */
    public long getLong(int index) {
        return Long.parseLong(parts[index]);
    }

    /**
     * Get a part as an integer at the specified index.
     *
     * @param index the index of the part to retrieve
     * @return the part parsed as an integer
     * @throws ArrayIndexOutOfBoundsException if the index is out of bounds
     * @throws NumberFormatException if the part cannot be parsed as an integer
     */
    public int getInt(int index) {
        return Integer.parseInt(parts[index]);
    }

    /**
     * Get a part as a boolean at the specified index.
     *
     * @param index the index of the part to retrieve
     * @return the part parsed as a boolean
     * @throws ArrayIndexOutOfBoundsException if the index is out of bounds
     */
    public boolean getBoolean(int index) {
        return Boolean.parseBoolean(parts[index]);
    }

    /**
     * Get a part as an enum value at the specified index.
     *
     * @param <T>       the enum type
     * @param index     the index of the part to retrieve
     * @param enumClass the class of the enum type
     * @return the part parsed as an enum value
     * @throws ArrayIndexOutOfBoundsException if the index is out of bounds
     * @throws IllegalArgumentException if the part is not a valid enum constant
     */
    @NotNull
    public <T extends Enum<T>> T getEnum(int index, @NotNull Class<T> enumClass) {
        return Enum.valueOf(enumClass, parts[index]);
    }
}