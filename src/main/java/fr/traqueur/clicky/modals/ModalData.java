package fr.traqueur.clicky.modals;

import net.dv8tion.jda.api.interactions.modals.ModalMapping;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Parsed data from a modal submission.
 * <p>
 * Provides convenient access to user-submitted values from modal text inputs,
 * with type-safe retrieval methods and optional value handling.
 * <p>
 * Example usage:
 * <pre>{@code
 * ModalData data = ModalData.from(event.getValues());
 *
 * // Get required field
 * String name = data.get("name");
 *
 * // Get optional field
 * Optional<String> bio = data.getOptional("bio");
 *
 * // Get with default
 * String country = data.getOrDefault("country", "Unknown");
 *
 * // Parse as number
 * int age = data.getInt("age");
 * }</pre>
 */
public class ModalData {

    private final Map<String, String> values;

    private ModalData(@NotNull Map<String, String> values) {
        this.values = values;
    }

    /**
     * Create ModalData from a list of modal mappings.
     *
     * @param mappings the modal mappings from a modal submission event
     * @return a new ModalData containing the submitted values
     */
    @NotNull
    public static ModalData from(@NotNull java.util.List<ModalMapping> mappings) {
        Map<String, String> values = mappings.stream()
                .collect(Collectors.toMap(
                        ModalMapping::getCustomId,
                        ModalMapping::getAsString
                ));
        return new ModalData(values);
    }

    /**
     * Get a required value by field ID.
     *
     * @param fieldId the unique identifier of the text input field
     * @return the value submitted for this field
     * @throws IllegalArgumentException if field is missing
     */
    @NotNull
    public String get(@NotNull String fieldId) {
        String value = values.get(fieldId);
        if (value == null) {
            throw new IllegalArgumentException("Missing required field: " + fieldId);
        }
        return value;
    }

    /**
     * Get an optional value by field ID.
     *
     * @param fieldId the unique identifier of the text input field
     * @return an Optional containing the value, or empty if missing or blank
     */
    @NotNull
    public Optional<String> getOptional(@NotNull String fieldId) {
        return Optional.ofNullable(values.get(fieldId))
                .filter(s -> !s.isBlank());
    }

    /**
     * Get a value with default fallback.
     *
     * @param fieldId      the unique identifier of the text input field
     * @param defaultValue the value to return if the field is missing or blank
     * @return the field value, or the default if not present
     */
    @NotNull
    public String getOrDefault(@NotNull String fieldId, @NotNull String defaultValue) {
        return getOptional(fieldId).orElse(defaultValue);
    }

    /**
     * Get value as integer.
     *
     * @param fieldId the unique identifier of the text input field
     * @return the value parsed as an integer
     * @throws NumberFormatException if value is not a valid integer
     */
    public int getInt(@NotNull String fieldId) {
        return Integer.parseInt(get(fieldId));
    }

    /**
     * Get value as integer with default.
     *
     * @param fieldId      the unique identifier of the text input field
     * @param defaultValue the value to return if the field is missing or blank
     * @return the field value parsed as an integer, or the default if not present
     * @throws NumberFormatException if the value is present but not a valid integer
     */
    public int getIntOrDefault(@NotNull String fieldId, int defaultValue) {
        return getOptional(fieldId)
                .map(Integer::parseInt)
                .orElse(defaultValue);
    }

    /**
     * Get value as long.
     *
     * @param fieldId the unique identifier of the text input field
     * @return the value parsed as a long
     * @throws NumberFormatException if value is not a valid long
     */
    public long getLong(@NotNull String fieldId) {
        return Long.parseLong(get(fieldId));
    }

    /**
     * Check if a field exists and is not blank.
     *
     * @param fieldId the unique identifier of the text input field
     * @return true if the field exists and has a non-blank value
     */
    public boolean has(@NotNull String fieldId) {
        return getOptional(fieldId).isPresent();
    }

    /**
     * Get all field IDs.
     *
     * @return a set of all field IDs present in this modal data
     */
    @NotNull
    public Set<String> fieldIds() {
        return Set.copyOf(values.keySet());
    }
}