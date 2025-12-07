package fr.traqueur.jdafluent.selects;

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

    /**
     * Constructs a new Selects instance.
     */
    public Selects() {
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
     * Internal: register a handler for a select menu ID.
     */
    <T> void registerHandler(
            @NotNull String id,
            @NotNull Consumer<SelectContext<T>> handler,
            @NotNull Function<String, T> deserializer
    ) {
        handlers.put(id, new HandlerEntry<>(handler, deserializer));
    }

    /**
     * Handle a select menu interaction event.
     *
     * @param event the select menu interaction event to handle
     */
    @SuppressWarnings("unchecked")
    public void handle(@NotNull StringSelectInteractionEvent event) {
        String menuId = event.getComponentId();

        HandlerEntry<?> entry = handlers.get(menuId);
        if (entry != null) {
            handleTyped(event, (HandlerEntry<Object>) entry);
        }
    }

    private <T> void handleTyped(@NotNull StringSelectInteractionEvent event, @NotNull HandlerEntry<T> entry) {
        List<T> values = event.getValues().stream()
                .map(entry.deserializer())
                .toList();

        entry.handler().accept(new SelectContext<>(event, values));
    }

    /**
     * Get this registry as a JDA listener.
     *
     * @return a ListenerAdapter that handles select menu interaction events
     */
    @NotNull
    public ListenerAdapter asListener() {
        return new ListenerAdapter() {
            @Override
            public void onStringSelectInteraction(@NotNull StringSelectInteractionEvent event) {
                handle(event);
            }
        };
    }

    private record HandlerEntry<T>(
            @NotNull Consumer<SelectContext<T>> handler,
            @NotNull Function<String, T> deserializer
    ) {}
}