package fr.traqueur.clicky.modals;

import fr.traqueur.clicky.InteractionMessages;
import fr.traqueur.clicky.internal.Interactions;
import net.dv8tion.jda.api.events.interaction.ModalInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * Factory and registry for modals.
 */
public class Modals {

    private final Map<String, Consumer<ModalContext>> handlers = new ConcurrentHashMap<>();
    private final ListenerAdapter listener = new ListenerAdapter() {
        @Override
        public void onModalInteraction(@NotNull ModalInteractionEvent event) {
            handle(event);
        }
    };
    private volatile InteractionMessages messages = InteractionMessages.defaults();

    /**
     * Constructs a new Modals instance.
     */
    public Modals() {
    }

    /**
     * Set the messages sent when a modal has no handler or its handler fails.
     *
     * @param messages the messages to use
     */
    public void messages(@NotNull InteractionMessages messages) {
        this.messages = messages;
    }

    /**
     * Create a new modal builder.
     *
     * @param id      unique identifier for this modal
     * @param handler called when the modal is submitted
     * @return a new ModalBuilder instance
     */
    @NotNull
    public ModalBuilder create(@NotNull String id, @NotNull Consumer<ModalContext> handler) {
        return new ModalBuilder(this, id, handler);
    }

    /**
     * Remove the handler of a modal.
     *
     * @param id the modal ID
     * @return true if a handler was removed
     */
    public boolean unregister(@NotNull String id) {
        return handlers.remove(id) != null;
    }

    /**
     * Internal: register a handler for a modal ID.
     */
    void registerHandler(@NotNull String id, @NotNull Consumer<ModalContext> handler) {
        if (handlers.put(id, handler) != null) {
            Interactions.warnReplaced("modal", id);
        }
    }

    /**
     * Handle a modal interaction event.
     *
     * @param event the modal interaction event to handle
     */
    public void handle(@NotNull ModalInteractionEvent event) {
        String modalId = event.getModalId();

        Consumer<ModalContext> handler = handlers.get(modalId);
        if (handler == null) {
            Interactions.replyEphemeral(event, messages.expired());
            return;
        }
        Interactions.run(event, "Modal handler '" + modalId + "'", messages.error(), () -> {
            ModalData data = ModalData.from(event.getValues());
            handler.accept(new ModalContext(event, data));
        });
    }

    /**
     * Get this registry as a JDA listener. Always returns the same instance.
     * <p>
     * Not needed when using {@code Clicky}, which already registers its own listener.
     *
     * @return a ListenerAdapter that handles modal interaction events
     */
    @NotNull
    public ListenerAdapter asListener() {
        return listener;
    }
}
