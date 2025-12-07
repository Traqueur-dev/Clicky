package fr.traqueur.jdafluent.modals;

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

    /**
     * Constructs a new Modals instance.
     */
    public Modals() {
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
     * Internal: register a handler for a modal ID.
     */
    void registerHandler(@NotNull String id, @NotNull Consumer<ModalContext> handler) {
        handlers.put(id, handler);
    }

    /**
     * Handle a modal interaction event.
     *
     * @param event the modal interaction event to handle
     */
    public void handle(@NotNull ModalInteractionEvent event) {
        String modalId = event.getModalId();

        Consumer<ModalContext> handler = handlers.get(modalId);
        if (handler != null) {
            ModalData data = ModalData.from(event.getValues());
            handler.accept(new ModalContext(event, data));
        }
    }

    /**
     * Get this registry as a JDA listener.
     *
     * @return a ListenerAdapter that handles modal interaction events
     */
    @NotNull
    public ListenerAdapter asListener() {
        return new ListenerAdapter() {
            @Override
            public void onModalInteraction(@NotNull ModalInteractionEvent event) {
                handle(event);
            }
        };
    }
}