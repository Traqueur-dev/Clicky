package fr.traqueur.jdafluent.modals;

import net.dv8tion.jda.api.interactions.modals.ModalMapping;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Parsed data from a modal submission.
 */
public class ModalData {

    private final Map<String, String> values;

    private ModalData(@NotNull Map<String, String> values) {
        this.values = values;
    }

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
     */
    @NotNull
    public Optional<String> getOptional(@NotNull String fieldId) {
        return Optional.ofNullable(values.get(fieldId))
                .filter(s -> !s.isBlank());
    }

    /**
     * Get a value with default fallback.
     */
    @NotNull
    public String getOrDefault(@NotNull String fieldId, @NotNull String defaultValue) {
        return getOptional(fieldId).orElse(defaultValue);
    }

    /**
     * Get value as integer.
     *
     * @throws NumberFormatException if value is not a valid integer
     */
    public int getInt(@NotNull String fieldId) {
        return Integer.parseInt(get(fieldId));
    }

    /**
     * Get value as integer with default.
     */
    public int getIntOrDefault(@NotNull String fieldId, int defaultValue) {
        return getOptional(fieldId)
                .map(Integer::parseInt)
                .orElse(defaultValue);
    }

    /**
     * Get value as long.
     */
    public long getLong(@NotNull String fieldId) {
        return Long.parseLong(get(fieldId));
    }

    /**
     * Check if a field exists and is not blank.
     */
    public boolean has(@NotNull String fieldId) {
        return getOptional(fieldId).isPresent();
    }

    /**
     * Get all field IDs.
     */
    @NotNull
    public Set<String> fieldIds() {
        return values.keySet();
    }
}