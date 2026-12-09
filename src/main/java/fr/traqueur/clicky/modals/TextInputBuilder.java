package fr.traqueur.clicky.modals;

import net.dv8tion.jda.api.components.label.Label;
import net.dv8tion.jda.api.components.textinput.TextInput;
import net.dv8tion.jda.api.components.textinput.TextInputStyle;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Fluent builder for text inputs in modals.
 * <p>
 * Provides a convenient way to create text input components for Discord modals
 * with customizable properties like placeholder text, default values, and length constraints.
 * <p>
 * Example usage:
 * <pre>{@code
 * TextInput nameInput = TextInputBuilder.shortText("name", "Your Name")
 *     .placeholder("Enter your name")
 *     .minLength(2)
 *     .maxLength(50)
 *     .required()
 *     .build();
 *
 * TextInput bioInput = TextInputBuilder.paragraph("bio", "About You")
 *     .placeholder("Tell us about yourself...")
 *     .optional()
 *     .maxLength(1000)
 *     .build();
 * }</pre>
 */
public class TextInputBuilder {

    private final String id;
    private final String label;
    private final TextInputStyle style;

    private boolean required = true;
    private String description;
    private String placeholder;
    private String defaultValue;
    private Integer minLength;
    private Integer maxLength;

    private TextInputBuilder(@NotNull String id, @NotNull String label, @NotNull TextInputStyle style) {
        this.id = id;
        this.label = label;
        this.style = style;
    }

    /**
     * Create a short text input builder (single line).
     *
     * @param id    the unique identifier for this input
     * @param label the label displayed above the input
     * @return a new TextInputBuilder for a short text input
     */
    @NotNull
    public static TextInputBuilder shortText(@NotNull String id, @NotNull String label) {
        return new TextInputBuilder(id, label, TextInputStyle.SHORT);
    }

    /**
     * Create a paragraph text input builder (multi-line).
     *
     * @param id    the unique identifier for this input
     * @param label the label displayed above the input
     * @return a new TextInputBuilder for a paragraph text input
     */
    @NotNull
    public static TextInputBuilder paragraph(@NotNull String id, @NotNull String label) {
        return new TextInputBuilder(id, label, TextInputStyle.PARAGRAPH);
    }

    /**
     * Set whether this input is required.
     *
     * @param required true if the input must be filled, false if optional
     * @return this builder for chaining
     */
    @NotNull
    public TextInputBuilder required(boolean required) {
        this.required = required;
        return this;
    }

    /**
     * Mark this input as required.
     *
     * @return this builder for chaining
     */
    @NotNull
    public TextInputBuilder required() {
        return required(true);
    }

    /**
     * Mark this input as optional.
     *
     * @return this builder for chaining
     */
    @NotNull
    public TextInputBuilder optional() {
        return required(false);
    }

    /**
     * Set the placeholder text shown when the input is empty.
     *
     * @param placeholder the placeholder text
     * @return this builder for chaining
     */
    @NotNull
    public TextInputBuilder placeholder(@NotNull String placeholder) {
        this.placeholder = placeholder;
        return this;
    }

    /**
     * Set the default value pre-filled in the input.
     *
     * @param defaultValue the default value
     * @return this builder for chaining
     */
    @NotNull
    public TextInputBuilder defaultValue(@NotNull String defaultValue) {
        this.defaultValue = defaultValue;
        return this;
    }

    /**
     * Set the minimum length required for the input.
     *
     * @param minLength the minimum number of characters
     * @return this builder for chaining
     */
    @NotNull
    public TextInputBuilder minLength(int minLength) {
        this.minLength = minLength;
        return this;
    }

    /**
     * Set the maximum length allowed for the input.
     *
     * @param maxLength the maximum number of characters
     * @return this builder for chaining
     */
    @NotNull
    public TextInputBuilder maxLength(int maxLength) {
        this.maxLength = maxLength;
        return this;
    }

    /**
     * Set both minimum and maximum length constraints.
     *
     * @param min the minimum number of characters
     * @param max the maximum number of characters
     * @return this builder for chaining
     */
    @NotNull
    public TextInputBuilder length(int min, int max) {
        this.minLength = min;
        this.maxLength = max;
        return this;
    }

    /**
     * Set the description shown under the label in the modal.
     *
     * @param description the description text
     * @return this builder for chaining
     */
    @NotNull
    public TextInputBuilder description(@NotNull String description) {
        this.description = description;
        return this;
    }

    /**
     * Get the description of this input.
     *
     * @return the description, or null if none
     */
    @Nullable
    public String getDescription() {
        return description;
    }

    /**
     * Build the labelled component placed in a modal (label, optional description, text input).
     *
     * @return the label component wrapping the text input
     */
    @NotNull
    public Label toLabel() {
        return Label.of(label, description, build());
    }

    /**
     * Get the label of this input.
     *
     * @return the input label
     */
    @NotNull
    public String getLabel() {
        return label;
    }

    /**
     * Build the TextInput component.
     *
     * @return the configured TextInput
     */
    @NotNull
    public TextInput build() {
        TextInput.Builder builder = TextInput.create(id, style)
                .setRequired(required);

        if (placeholder != null) {
            builder.setPlaceholder(placeholder);
        }
        if (defaultValue != null) {
            builder.setValue(defaultValue);
        }
        if (minLength != null) {
            builder.setMinLength(minLength);
        }
        if (maxLength != null) {
            builder.setMaxLength(maxLength);
        }

        return builder.build();
    }
}