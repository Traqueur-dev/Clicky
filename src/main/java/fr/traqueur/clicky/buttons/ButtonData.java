package fr.traqueur.clicky.buttons;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Parsed data from a button/component ID.
 * <p>
 * Component IDs in Discord can carry additional data by encoding values separated
 * by a delimiter. This class provides utilities to parse and encode such data.
 * <p>
 * IDs follow the format: {@code baseId::data1::data2::...}. Values are escaped when encoded
 * ({@code \} becomes {@code \\} and {@code :} becomes {@code \:}), so a value may safely contain
 * {@code ::} or be empty. Discord limits a full component ID to {@value #MAX_ID_LENGTH} characters.
 * <p>
 * Example usage:
 * <pre>{@code
 * // Encoding data into an ID
 * String buttonId = "delete" + ButtonData.SEPARATOR + ButtonData.encode(userId, itemId);
 * // Results in: "delete::123456::789"
 *
 * // Parsing data from an ID
 * ButtonData data = ButtonData.parse(event.getComponentId());
 * String action = data.get(0);      // "delete"
 * long userId = data.getLong(1);    // 123456
 * long itemId = data.getLong(2);    // 789
 * }</pre>
 */
public final class ButtonData {

    /**
     * The separator used to delimit data parts in component IDs.
     */
    public static final String SEPARATOR = "::";

    /**
     * Maximum length of a Discord component custom ID.
     */
    public static final int MAX_ID_LENGTH = 100;

    private static final char ESCAPE = '\\';
    private static final ButtonData EMPTY = new ButtonData(List.of());

    private final List<String> parts;

    private ButtonData(@NotNull List<String> parts) {
        this.parts = List.copyOf(parts);
    }

    /**
     * Create ButtonData from already-decoded parts.
     *
     * @param parts the parts
     * @return a new ButtonData
     */
    @NotNull
    public static ButtonData of(@NotNull String... parts) {
        return parts.length == 0 ? EMPTY : new ButtonData(Arrays.asList(parts));
    }

    /**
     * Parse a raw component ID (or the data part of one) into ButtonData.
     *
     * @param raw the raw string
     * @return the parsed ButtonData, or empty if the input is empty
     */
    @NotNull
    public static ButtonData parse(@NotNull String raw) {
        return raw.isEmpty() ? EMPTY : new ButtonData(split(raw));
    }

    /**
     * Parse the data part that follows {@code baseId::}. Unlike {@link #parse(String)}, an empty payload
     * is one empty value, because the separator was present.
     */
    @NotNull
    static ButtonData parsePayload(@NotNull String payload) {
        return new ButtonData(split(payload));
    }

    /**
     * Encode multiple values into a component ID fragment, escaping each value.
     *
     * @param values the values to encode (converted with {@link String#valueOf(Object)})
     * @return the encoded fragment
     */
    @NotNull
    public static String encode(@NotNull Object... values) {
        return Arrays.stream(values)
                .map(value -> escape(String.valueOf(value)))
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
     * Check that a full component ID fits Discord's limit.
     *
     * @param id the full component ID
     * @return the same ID
     * @throws IllegalArgumentException if the ID is longer than {@value #MAX_ID_LENGTH} characters
     */
    @NotNull
    public static String checkLength(@NotNull String id) {
        if (id.length() > MAX_ID_LENGTH) {
            throw new IllegalArgumentException("Component ID is " + id.length() + " characters long, Discord allows "
                    + MAX_ID_LENGTH + ". Shorten the base ID or the encoded data: " + id);
        }
        return id;
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace(":", "\\:");
    }

    private static List<String> split(String raw) {
        List<String> out = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c == ESCAPE && i + 1 < raw.length()) {
                current.append(raw.charAt(++i));
            } else if (c == ':' && i + 1 < raw.length() && raw.charAt(i + 1) == ':') {
                out.add(current.toString());
                current.setLength(0);
                i++;
            } else {
                current.append(c);
            }
        }
        out.add(current.toString());
        return out;
    }

    /**
     * The decoded parts.
     *
     * @return an unmodifiable list of parts
     */
    @NotNull
    public List<String> parts() {
        return parts;
    }

    /**
     * Check if this ButtonData contains no parts.
     *
     * @return true if there are no parts, false otherwise
     */
    public boolean isEmpty() {
        return parts.isEmpty();
    }

    /**
     * Get the number of parts in this ButtonData.
     *
     * @return the number of parts
     */
    public int size() {
        return parts.size();
    }

    /**
     * Get a part as a string at the specified index.
     *
     * @param index the index of the part to retrieve
     * @return the part at the specified index
     * @throws IndexOutOfBoundsException if the index is out of bounds
     */
    @NotNull
    public String get(int index) {
        return parts.get(index);
    }

    /**
     * Get a part as a long at the specified index.
     *
     * @param index the index of the part to retrieve
     * @return the part parsed as a long
     * @throws IndexOutOfBoundsException if the index is out of bounds
     * @throws NumberFormatException     if the part cannot be parsed as a long
     */
    public long getLong(int index) {
        return Long.parseLong(get(index));
    }

    /**
     * Get a part as an integer at the specified index.
     *
     * @param index the index of the part to retrieve
     * @return the part parsed as an integer
     * @throws IndexOutOfBoundsException if the index is out of bounds
     * @throws NumberFormatException     if the part cannot be parsed as an integer
     */
    public int getInt(int index) {
        return Integer.parseInt(get(index));
    }

    /**
     * Get a part as a boolean at the specified index.
     *
     * @param index the index of the part to retrieve
     * @return the part parsed as a boolean
     * @throws IndexOutOfBoundsException if the index is out of bounds
     */
    public boolean getBoolean(int index) {
        return Boolean.parseBoolean(get(index));
    }

    /**
     * Get a part as an enum value at the specified index.
     *
     * @param <T>       the enum type
     * @param index     the index of the part to retrieve
     * @param enumClass the class of the enum type
     * @return the part parsed as an enum value
     * @throws IndexOutOfBoundsException if the index is out of bounds
     * @throws IllegalArgumentException  if the part is not a valid enum constant
     */
    @NotNull
    public <T extends Enum<T>> T getEnum(int index, @NotNull Class<T> enumClass) {
        return Enum.valueOf(enumClass, get(index));
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof ButtonData other && parts.equals(other.parts);
    }

    @Override
    public int hashCode() {
        return parts.hashCode();
    }

    @Override
    public String toString() {
        return "ButtonData" + parts;
    }
}
