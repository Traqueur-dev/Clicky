package fr.traqueur.jdafluent.modals;

import net.dv8tion.jda.api.components.label.Label;
import net.dv8tion.jda.api.interactions.callbacks.IModalCallback;
import net.dv8tion.jda.api.modals.Modal;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Fluent builder for modals.
 */
public class ModalBuilder {

    private final Modals modals;
    private final String id;
    private final Consumer<ModalContext> handler;
    private final List<FieldDefinition> fields = new ArrayList<>();

    private String title;

    /**
     * Creates a new modal builder.
     *
     * @param modals the modals registry
     * @param id the unique identifier for this modal
     * @param handler the handler called when the modal is submitted
     */
    public ModalBuilder(
            @NotNull Modals modals,
            @NotNull String id,
            @NotNull Consumer<ModalContext> handler
    ) {
        this.modals = modals;
        this.id = id;
        this.handler = handler;
    }

    /**
     * Set the modal title.
     *
     * @param title the title to display
     * @return this builder for chaining
     */
    @NotNull
    public ModalBuilder title(@NotNull String title) {
        this.title = title;
        return this;
    }

    /**
     * Add a short text input field.
     *
     * @param fieldId the unique identifier for this field
     * @param label the label displayed for this field
     * @return this builder for chaining
     */
    @NotNull
    public ModalBuilder shortText(@NotNull String fieldId, @NotNull String label) {
        fields.add(new FieldDefinition(TextInputBuilder.shortText(fieldId, label), null));
        return this;
    }

    /**
     * Add a short text input field with custom configuration.
     *
     * @param fieldId the unique identifier for this field
     * @param label the label displayed for this field
     * @param configurator the function to configure the text input builder
     * @return this builder for chaining
     */
    @NotNull
    public ModalBuilder shortText(@NotNull String fieldId, @NotNull String label, @NotNull Consumer<TextInputBuilder> configurator) {
        TextInputBuilder builder = TextInputBuilder.shortText(fieldId, label);
        configurator.accept(builder);
        fields.add(new FieldDefinition(builder, null));
        return this;
    }

    /**
     * Add a short text input field with description.
     *
     * @param fieldId the unique identifier for this field
     * @param label the label displayed for this field
     * @param description the description for this field
     * @return this builder for chaining
     */
    @NotNull
    public ModalBuilder shortText(@NotNull String fieldId, @NotNull String label, @Nullable String description) {
        fields.add(new FieldDefinition(TextInputBuilder.shortText(fieldId, label), description));
        return this;
    }

    /**
     * Add a short text input field with description and custom configuration.
     *
     * @param fieldId the unique identifier for this field
     * @param label the label displayed for this field
     * @param description the description for this field
     * @param configurator the function to configure the text input builder
     * @return this builder for chaining
     */
    @NotNull
    public ModalBuilder shortText(@NotNull String fieldId, @NotNull String label, @Nullable String description, @NotNull Consumer<TextInputBuilder> configurator) {
        TextInputBuilder builder = TextInputBuilder.shortText(fieldId, label);
        configurator.accept(builder);
        fields.add(new FieldDefinition(builder, description));
        return this;
    }

    /**
     * Add a paragraph text input field.
     *
     * @param fieldId the unique identifier for this field
     * @param label the label displayed for this field
     * @return this builder for chaining
     */
    @NotNull
    public ModalBuilder paragraph(@NotNull String fieldId, @NotNull String label) {
        fields.add(new FieldDefinition(TextInputBuilder.paragraph(fieldId, label), null));
        return this;
    }

    /**
     * Add a paragraph text input field with custom configuration.
     *
     * @param fieldId the unique identifier for this field
     * @param label the label displayed for this field
     * @param configurator the function to configure the text input builder
     * @return this builder for chaining
     */
    @NotNull
    public ModalBuilder paragraph(@NotNull String fieldId, @NotNull String label, @NotNull Consumer<TextInputBuilder> configurator) {
        TextInputBuilder builder = TextInputBuilder.paragraph(fieldId, label);
        configurator.accept(builder);
        fields.add(new FieldDefinition(builder, null));
        return this;
    }

    /**
     * Add a paragraph text input field with description.
     *
     * @param fieldId the unique identifier for this field
     * @param label the label displayed for this field
     * @param description the description for this field
     * @return this builder for chaining
     */
    @NotNull
    public ModalBuilder paragraph(@NotNull String fieldId, @NotNull String label, @Nullable String description) {
        fields.add(new FieldDefinition(TextInputBuilder.paragraph(fieldId, label), description));
        return this;
    }

    /**
     * Add a paragraph text input field with description and custom configuration.
     *
     * @param fieldId the unique identifier for this field
     * @param label the label displayed for this field
     * @param description the description for this field
     * @param configurator the function to configure the text input builder
     * @return this builder for chaining
     */
    @NotNull
    public ModalBuilder paragraph(@NotNull String fieldId, @NotNull String label, @Nullable String description, @NotNull Consumer<TextInputBuilder> configurator) {
        TextInputBuilder builder = TextInputBuilder.paragraph(fieldId, label);
        configurator.accept(builder);
        fields.add(new FieldDefinition(builder, description));
        return this;
    }

    /**
     * Build and register the modal.
     *
     * @return the built modal ready to be shown
     * @throws IllegalStateException if title is not set or no fields are added
     */
    @NotNull
    public BuiltModal build() {
        if (title == null) {
            throw new IllegalStateException("Modal title is required");
        }
        if (fields.isEmpty()) {
            throw new IllegalStateException("Modal must have at least one field");
        }
        if (fields.size() > Modal.MAX_COMPONENTS) {
            throw new IllegalStateException("Modal cannot have more than " + Modal.MAX_COMPONENTS + " fields");
        }

        // Register handler
        modals.registerHandler(id, handler);

        return new BuiltModal(id, title, List.copyOf(fields));
    }

    private record FieldDefinition(TextInputBuilder builder, @Nullable String description) {
    }

    /**
     * Represents a built modal that can be shown.
     *
     * @param id the unique identifier for this modal
     * @param title the title displayed on the modal
     * @param fields the list of field definitions in this modal
     */
    public record BuiltModal(String id, String title, List<FieldDefinition> fields) {
        /**
         * Show this modal to the user.
         *
         * @param callback the callback to send the modal reply to
         */
        public void show(@NotNull IModalCallback callback) {
            callback.replyModal(toModal()).queue();
        }

        /**
         * Build the JDA Modal object.
         *
         * @return the constructed JDA Modal
         */
        @NotNull
        public Modal toModal() {
            Modal.Builder builder = Modal.create(id, title);

            for (FieldDefinition field : fields) {
                Label label = Label.of(field.builder().getLabel(), field.description(), field.builder().build());
                builder.addComponents(label);
            }

            return builder.build();
        }
    }
}