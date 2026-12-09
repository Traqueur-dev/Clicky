package fr.traqueur.clicky.modals;

import net.dv8tion.jda.api.interactions.callbacks.IModalCallback;
import net.dv8tion.jda.api.modals.Modal;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Fluent builder for modals.
 */
public class ModalBuilder {

    /**
     * Maximum length of a modal title allowed by Discord.
     */
    public static final int MAX_TITLE_LENGTH = 45;

    private final Modals modals;
    private final String id;
    private final Consumer<ModalContext> handler;
    private final List<TextInputBuilder> fields = new ArrayList<>();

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
     * @param title the title to display (at most {@value #MAX_TITLE_LENGTH} characters)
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
        return shortText(fieldId, label, b -> {});
    }

    /**
     * Add a short text input field with custom configuration (required, placeholder, description, lengths…).
     *
     * @param fieldId the unique identifier for this field
     * @param label the label displayed for this field
     * @param configurator the function to configure the text input builder
     * @return this builder for chaining
     */
    @NotNull
    public ModalBuilder shortText(@NotNull String fieldId, @NotNull String label, @NotNull Consumer<TextInputBuilder> configurator) {
        return field(TextInputBuilder.shortText(fieldId, label), configurator);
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
        return paragraph(fieldId, label, b -> {});
    }

    /**
     * Add a paragraph text input field with custom configuration (required, placeholder, description, lengths…).
     *
     * @param fieldId the unique identifier for this field
     * @param label the label displayed for this field
     * @param configurator the function to configure the text input builder
     * @return this builder for chaining
     */
    @NotNull
    public ModalBuilder paragraph(@NotNull String fieldId, @NotNull String label, @NotNull Consumer<TextInputBuilder> configurator) {
        return field(TextInputBuilder.paragraph(fieldId, label), configurator);
    }

    private ModalBuilder field(TextInputBuilder builder, Consumer<TextInputBuilder> configurator) {
        configurator.accept(builder);
        fields.add(builder);
        return this;
    }

    /**
     * Build and register the modal.
     *
     * @return the built modal ready to be shown
     * @throws IllegalStateException if the title is missing or too long, or the field count is invalid
     */
    @NotNull
    public BuiltModal build() {
        if (title == null || title.isBlank()) {
            throw new IllegalStateException("Modal title is required");
        }
        if (title.length() > MAX_TITLE_LENGTH) {
            throw new IllegalStateException("Modal title is " + title.length() + " characters long, Discord allows " + MAX_TITLE_LENGTH);
        }
        if (fields.isEmpty()) {
            throw new IllegalStateException("Modal must have at least one field");
        }
        if (fields.size() > Modal.MAX_COMPONENTS) {
            throw new IllegalStateException("Modal cannot have more than " + Modal.MAX_COMPONENTS + " fields");
        }

        Modal.Builder builder = Modal.create(id, title);
        fields.forEach(field -> builder.addComponents(field.toLabel()));
        Modal modal = builder.build();

        // Register handler only once the modal is known to be valid
        modals.registerHandler(id, handler);

        return new BuiltModal(id, title, modal);
    }

    /**
     * Represents a built modal that can be shown. Immutable.
     *
     * @param id the unique identifier for this modal
     * @param title the title displayed on the modal
     * @param modal the JDA modal
     */
    public record BuiltModal(@NotNull String id, @NotNull String title, @NotNull Modal modal) {
        /**
         * Show this modal to the user.
         *
         * @param callback the callback to send the modal reply to
         */
        public void show(@NotNull IModalCallback callback) {
            callback.replyModal(modal).queue();
        }

        /**
         * Get the JDA Modal object.
         *
         * @return the JDA Modal
         */
        @NotNull
        public Modal toModal() {
            return modal;
        }
    }
}
