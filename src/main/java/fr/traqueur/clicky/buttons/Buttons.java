package fr.traqueur.clicky.buttons;

import fr.traqueur.clicky.InteractionMessages;
import fr.traqueur.clicky.internal.Interactions;
import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.components.buttons.ButtonStyle;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.time.Instant;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * Central registry for button handlers.
 * <p>
 * Every click is answered: an unknown or expired button gets the ephemeral
 * {@link InteractionMessages#expired()} message, and a handler that throws is logged and
 * answered with {@link InteractionMessages#error()}.
 */
public class Buttons {

    private final Map<String, Handler> handlers = new ConcurrentHashMap<>();
    private final Map<String, ScheduledFuture<?>> cleanups = new ConcurrentHashMap<>();
    private final ScheduledExecutorService cleaner = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "clicky-cleaner");
        t.setDaemon(true);
        return t;
    });
    private final ListenerAdapter listener = new ListenerAdapter() {
        @Override
        public void onButtonInteraction(@NotNull ButtonInteractionEvent event) {
            handle(event);
        }
    };
    private volatile InteractionMessages messages = InteractionMessages.defaults();

    /**
     * Creates a new Buttons registry with default settings.
     */
    public Buttons() {
        // Default constructor
    }

    /**
     * Set the messages sent when a button has expired or its handler fails.
     *
     * @param messages the messages to use
     */
    public void messages(@NotNull InteractionMessages messages) {
        this.messages = messages;
    }

    /**
     * Register a permanent handler with data support.
     *
     * @param baseId  the base identifier for buttons created from this handler
     * @param handler the handler to call with event and data
     * @return a button factory for creating buttons with this handler
     * @throws IllegalArgumentException if the base ID is blank, too long or contains {@code ::}
     */
    @NotNull
    public ButtonFactory register(@NotNull String baseId, @NotNull BiConsumer<ButtonInteractionEvent, ButtonData> handler) {
        validateBaseId(baseId);
        put(baseId, new Handler(handler, null, null));
        return new ButtonFactory(baseId);
    }

    /**
     * Register a permanent handler without data.
     *
     * @param baseId  the base identifier for buttons created from this handler
     * @param handler the handler to call with the event
     * @return a button factory for creating buttons with this handler
     */
    @NotNull
    public ButtonFactory register(@NotNull String baseId, @NotNull Consumer<ButtonInteractionEvent> handler) {
        return register(baseId, (event, data) -> handler.accept(event));
    }

    /**
     * Remove a handler. Buttons already sent with this ID will answer with the expired message.
     *
     * @param id the base ID or button ID to remove
     * @return true if a handler was removed
     */
    public boolean unregister(@NotNull String id) {
        return remove(id);
    }

    /**
     * Register a one-shot handler (removed after first click).
     *
     * @param style   the button style
     * @param label   the button label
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
        String id = newId();
        registerExpiring(id, handler, timeout, () -> remove(id));
        return Button.of(style, id, label);
    }

    /**
     * Register a temporary handler (stays active until timeout, multi-click allowed).
     *
     * @param style   the button style
     * @param label   the button label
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
        String id = newId();
        registerExpiring(id, handler, timeout, null);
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
     * Internal: register a handler that expires after the timeout.
     *
     * @param id      the button identifier
     * @param handler the handler to call when clicked
     * @param timeout the duration before the button expires
     * @param claim   checked atomically before running the handler; false means "already used"
     */
    void registerExpiring(@NotNull String id, @NotNull Consumer<ButtonInteractionEvent> handler,
                          @NotNull Duration timeout, @Nullable BooleanSupplier claim) {
        put(id, new Handler((event, data) -> handler.accept(event), Instant.now().plus(timeout), claim));
        try {
            cleanups.put(id, cleaner.schedule(() -> remove(id), timeout.toMillis(), TimeUnit.MILLISECONDS));
        } catch (RejectedExecutionException shutDown) {
            // Registry shut down: the expiry date still deactivates the handler.
        }
    }

    /**
     * Internal: remove multiple handlers.
     *
     * @param ids the collection of handler identifiers to remove
     */
    void removeAll(@NotNull Collection<String> ids) {
        ids.forEach(this::remove);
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
        if (exact != null) {
            dispatch(event, buttonId, exact, ButtonData.empty());
            return;
        }

        // 2. Data handler (format: baseId::data)
        int separator = buttonId.indexOf(ButtonData.SEPARATOR);
        if (separator > 0) {
            String baseId = buttonId.substring(0, separator);
            Handler dataHandler = handlers.get(baseId);
            if (dataHandler != null) {
                String payload = buttonId.substring(separator + ButtonData.SEPARATOR.length());
                dispatch(event, baseId, dataHandler, ButtonData.parsePayload(payload));
                return;
            }
        }

        Interactions.replyEphemeral(event, messages.expired());
    }

    private void dispatch(ButtonInteractionEvent event, String id, Handler handler, ButtonData data) {
        if (!handler.isActive()) {
            handlers.remove(id, handler);
            Interactions.replyEphemeral(event, messages.expired());
            return;
        }
        if (handler.claim() != null && !handler.claim().getAsBoolean()) {
            Interactions.replyEphemeral(event, messages.expired());
            return;
        }
        Interactions.run(event, "Button handler '" + id + "'", messages.error(),
                () -> handler.action().accept(event, data));
    }

    /**
     * Get this registry as a JDA listener. Always returns the same instance.
     * <p>
     * Not needed when using {@code Clicky}, which already registers its own listener.
     *
     * @return a listener adapter that handles button interactions
     */
    @NotNull
    public ListenerAdapter asListener() {
        return listener;
    }

    /**
     * Shutdown the cleaner executor.
     */
    public void shutdown() {
        cleaner.shutdownNow();
        cleanups.clear();
    }

    private boolean remove(String id) {
        ScheduledFuture<?> cleanup = cleanups.remove(id);
        if (cleanup != null) {
            cleanup.cancel(false);
        }
        return handlers.remove(id) != null;
    }

    private void put(String id, Handler handler) {
        if (handlers.put(id, handler) != null) {
            Interactions.warnReplaced("button", id);
        }
    }

    private static String newId() {
        return UUID.randomUUID().toString();
    }

    private static void validateBaseId(String baseId) {
        if (baseId.isBlank()) {
            throw new IllegalArgumentException("Button base ID must not be blank");
        }
        if (baseId.contains(ButtonData.SEPARATOR)) {
            throw new IllegalArgumentException("Button base ID must not contain '" + ButtonData.SEPARATOR + "': " + baseId);
        }
        ButtonData.checkLength(baseId);
    }

    private record Handler(
            @NotNull BiConsumer<ButtonInteractionEvent, ButtonData> action,
            @Nullable Instant expiresAt,
            @Nullable BooleanSupplier claim
    ) {
        boolean isActive() {
            return expiresAt == null || !Instant.now().isAfter(expiresAt);
        }
    }
}
