package fr.traqueur.clicky.selects;

import fr.traqueur.clicky.InteractionMessages;
import fr.traqueur.clicky.internal.Interactions;
import net.dv8tion.jda.api.events.interaction.component.StringSelectInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Factory and registry for select menus.
 */
public class Selects {

    private final Map<String, HandlerEntry<?>> handlers = new ConcurrentHashMap<>();
    private final ListenerAdapter listener = new ListenerAdapter() {
        @Override
        public void onStringSelectInteraction(@NotNull StringSelectInteractionEvent event) {
            handle(event);
        }
    };
    private volatile InteractionMessages messages = InteractionMessages.defaults();

    /**
     * Constructs a new Selects instance.
     */
    public Selects() {
    }

    /**
     * Set the messages sent when a select menu has no handler or its handler fails.
     *
     * @param messages the messages to use
     */
    public void messages(@NotNull InteractionMessages messages) {
        this.messages = messages;
    }

    /**
     * Create a new select menu builder.
     *
     * @param id      unique identifier for this select menu
     * @param handler called when an option is selected
     * @param <T>     the type of values in this select menu
     * @return a new SelectMenuBuilder instance
     */
    @NotNull
    public <T> SelectMenuBuilder<T> create(@NotNull String id, @NotNull Consumer<SelectContext<T>> handler) {
        return new SelectMenuBuilder<>(this, id, handler);
    }

    /**
     * Remove the handler of a select menu.
     *
     * @param id the select menu ID
     * @return true if a handler was removed
     */
    public boolean unregister(@NotNull String id) {
        return handlers.remove(id) != null;
    }

    /**
     * Internal: register a handler for a select menu ID.
     */
    <T> void registerHandler(
            @NotNull String id,
            @NotNull Consumer<SelectContext<T>> handler,
            @NotNull Function<String, T> deserializer
    ) {
        if (handlers.put(id, new HandlerEntry<>(handler, deserializer)) != null) {
            Interactions.warnReplaced("select menu", id);
        }
    }

    /**
     * Handle a select menu interaction event.
     *
     * @param event the select menu interaction event to handle
     */
    public void handle(@NotNull StringSelectInteractionEvent event) {
        String menuId = event.getComponentId();

        HandlerEntry<?> entry = handlers.get(menuId);
        if (entry == null) {
            Interactions.replyEphemeral(event, messages.expired());
            return;
        }
        Interactions.run(event, "Select menu handler '" + menuId + "'", messages.error(),
                () -> entry.dispatch(event));
    }

    /**
     * Get this registry as a JDA listener. Always returns the same instance.
     * <p>
     * Not needed when using {@code Clicky}, which already registers its own listener.
     *
     * @return a ListenerAdapter that handles select menu interaction events
     */
    @NotNull
    public ListenerAdapter asListener() {
        return listener;
    }

    private record HandlerEntry<T>(
            @NotNull Consumer<SelectContext<T>> handler,
            @NotNull Function<String, T> deserializer
    ) {
        void dispatch(StringSelectInteractionEvent event) {
            List<T> values = event.getValues().stream()
                    .map(deserializer)
                    .toList();
            handler.accept(new SelectContext<>(event, values));
        }
    }
}
