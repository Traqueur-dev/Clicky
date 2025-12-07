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
     * Register a permanent handler with data support.
     */
    @NotNull
    public ButtonFactory register(@NotNull String baseId, @NotNull BiConsumer<ButtonInteractionEvent, ButtonData> handler) {
        handlers.put(baseId, new Handler(handler, null));
        return new ButtonFactory(baseId);
    }

    /**
     * Register a permanent handler without data.
     */
    @NotNull
    public ButtonFactory register(@NotNull String baseId, @NotNull Consumer<ButtonInteractionEvent> handler) {
        return register(baseId, (event, data) -> handler.accept(event));
    }

    /**
     * Register a one-shot handler (removed after first click).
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
     */
    @NotNull
    public OneShotGroup group(@NotNull Duration timeout) {
        return new OneShotGroup(this, timeout);
    }

    /**
     * Internal: register a temporary handler by ID.
     */
    void registerTemporary(@NotNull String id, @NotNull Consumer<ButtonInteractionEvent> handler, @NotNull Duration timeout) {
        handlers.put(id, new Handler((event, data) -> handler.accept(event), Instant.now().plus(timeout)));
        scheduleCleanup(id, timeout);
    }

    /**
     * Internal: remove multiple handlers.
     */
    void removeAll(@NotNull Collection<String> ids) {
        ids.forEach(handlers::remove);
    }

    /**
     * Handle a button interaction event.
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