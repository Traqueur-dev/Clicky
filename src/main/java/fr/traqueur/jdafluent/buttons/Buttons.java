package fr.traqueur.jdafluent.buttons;

import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.components.buttons.ButtonStyle;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.time.Instant;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Central registry for button handlers.
 */
public class Buttons {

    private final Map<String, Handler> handlers = new ConcurrentHashMap<>();
    private final ScheduledExecutorService cleaner = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "jda-fluent-cleaner");
        t.setDaemon(true);
        return t;
    });

    /**
     * Creates a new Buttons registry with default settings.
     */
    public Buttons() {
        // Default constructor
    }

    /**
     * Register a permanent handler with data support.
     *
     * @param baseId the base identifier for buttons created from this handler
     * @param handler the handler to call with event and data
     * @return a button factory for creating buttons with this handler
     */
    @NotNull
    public ButtonFactory register(@NotNull String baseId, @NotNull BiConsumer<ButtonInteractionEvent, ButtonData> handler) {
        handlers.put(baseId, new Handler(handler, null));
        return new ButtonFactory(baseId);
    }

    /**
     * Register a permanent handler without data.
     *
     * @param baseId the base identifier for buttons created from this handler
     * @param handler the handler to call with the event
     * @return a button factory for creating buttons with this handler
     */
    @NotNull
    public ButtonFactory register(@NotNull String baseId, @NotNull Consumer<ButtonInteractionEvent> handler) {
        return register(baseId, (event, data) -> handler.accept(event));
    }

    /**
     * Register a one-shot handler (removed after first click).
     *
     * @param style the button style
     * @param label the button label
     * @param timeout the duration before the button expires
     * @param handler the handler to call when clicked
     * @return the created button
     */
    @NotNull
    public Button oneShot(
            @NotNull ButtonStyle style,
            @NotNull String label,
            @NotNull Duration timeout,
            @NotNull Consumer<ButtonInteractionEvent> handler
    ) {
        String id = UUID.randomUUID().toString();

        handlers.put(id, new Handler((event, data) -> {
            handlers.remove(id);
            handler.accept(event);
        }, Instant.now().plus(timeout)));

        scheduleCleanup(id, timeout);

        return Button.of(style, id, label);
    }

    /**
     * Register a temporary handler (stays active until timeout, multi-click allowed).
     *
     * @param style the button style
     * @param label the button label
     * @param timeout the duration before the button expires
     * @param handler the handler to call when clicked
     * @return the created button
     */
    @NotNull
    public Button temporary(
            @NotNull ButtonStyle style,
            @NotNull String label,
            @NotNull Duration timeout,
            @NotNull Consumer<ButtonInteractionEvent> handler
    ) {
        String id = UUID.randomUUID().toString();

        handlers.put(id, new Handler((event, data) -> handler.accept(event), Instant.now().plus(timeout)));
        scheduleCleanup(id, timeout);

        return Button.of(style, id, label);
    }

    /**
     * Create a group of linked buttons (one click invalidates all).
     *
     * @param timeout the duration before the buttons expire
     * @return a new one-shot group
     */
    @NotNull
    public OneShotGroup group(@NotNull Duration timeout) {
        return new OneShotGroup(this, timeout);
    }

    /**
     * Internal: register a temporary handler by ID.
     *
     * @param id the button identifier
     * @param handler the handler to call when clicked
     * @param timeout the duration before the button expires
     */
    void registerTemporary(@NotNull String id, @NotNull Consumer<ButtonInteractionEvent> handler, @NotNull Duration timeout) {
        handlers.put(id, new Handler((event, data) -> handler.accept(event), Instant.now().plus(timeout)));
        scheduleCleanup(id, timeout);
    }

    /**
     * Internal: remove multiple handlers.
     *
     * @param ids the collection of handler identifiers to remove
     */
    void removeAll(@NotNull Collection<String> ids) {
        ids.forEach(handlers::remove);
    }

    /**
     * Handle a button interaction event.
     *
     * @param event the button interaction event to handle
     */
    public void handle(@NotNull ButtonInteractionEvent event) {
        String buttonId = event.getComponentId();

        // 1. Exact match (one-shot, temporary, simple permanent)
        Handler exact = handlers.get(buttonId);
        if (exact != null && exact.isActive()) {
            exact.handler().accept(event, ButtonData.empty());
            return;
        }

        // 2. Parse for data handler (format: baseId::data)
        if (buttonId.contains(ButtonData.SEPARATOR)) {
            String[] parts = buttonId.split(ButtonData.SEPARATOR, 2);
            String baseId = parts[0];

            Handler dataHandler = handlers.get(baseId);
            if (dataHandler != null && dataHandler.isActive()) {
                ButtonData data = ButtonData.parse(parts[1]);
                dataHandler.handler().accept(event, data);
            }
        }
    }

    /**
     * Get this registry as a JDA listener.
     *
     * @return a listener adapter that handles button interactions
     */
    @NotNull
    public ListenerAdapter asListener() {
        return new ListenerAdapter() {
            @Override
            public void onButtonInteraction(@NotNull ButtonInteractionEvent event) {
                handle(event);
            }
        };
    }

    /**
     * Shutdown the cleaner executor.
     */
    public void shutdown() {
        cleaner.shutdown();
    }

    private void scheduleCleanup(String id, Duration timeout) {
        cleaner.schedule(() -> handlers.remove(id), timeout.toMillis(), TimeUnit.MILLISECONDS);
    }

    private record Handler(
            BiConsumer<ButtonInteractionEvent, ButtonData> handler,
            Instant expiresAt
    ) {
        boolean isActive() {
            return expiresAt == null || !Instant.now().isAfter(expiresAt);
        }
    }
}