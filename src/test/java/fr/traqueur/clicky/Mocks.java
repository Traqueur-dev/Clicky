package fr.traqueur.clicky;

import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.interactions.callbacks.IMessageEditCallback;
import net.dv8tion.jda.api.interactions.callbacks.IReplyCallback;
import net.dv8tion.jda.api.requests.restaction.interactions.MessageEditCallbackAction;
import net.dv8tion.jda.api.requests.restaction.interactions.ReplyCallbackAction;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Mock helpers for interaction events.
 */
public final class Mocks {

    private Mocks() {
    }

    /**
     * A button click on the given component ID, with reply/edit chains stubbed.
     */
    public static ButtonInteractionEvent buttonEvent(String componentId) {
        ButtonInteractionEvent event = mock(ButtonInteractionEvent.class);
        when(event.getComponentId()).thenReturn(componentId);
        stubReply(event);
        stubEdit(event);
        return event;
    }

    /**
     * Run all tasks at the same moment from different threads, and wait for them.
     */
    public static void concurrently(List<Runnable> tasks) throws InterruptedException {
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(tasks.size());
        ExecutorService pool = Executors.newFixedThreadPool(tasks.size());
        try {
            for (Runnable task : tasks) {
                pool.execute(() -> {
                    try {
                        start.await();
                        task.run();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        done.countDown();
                    }
                });
            }
            start.countDown();
            if (!done.await(10, TimeUnit.SECONDS)) {
                throw new AssertionError("Concurrent tasks did not finish");
            }
        } finally {
            pool.shutdownNow();
        }
    }

    /**
     * Stub {@code reply(String)} so the chain {@code reply(..).setEphemeral(..).queue(..)} works.
     */
    public static ReplyCallbackAction stubReply(IReplyCallback event) {
        ReplyCallbackAction action = mock(ReplyCallbackAction.class, RETURNS_SELF);
        when(event.reply(anyString())).thenReturn(action);
        return action;
    }

    /**
     * Stub {@code editMessage(String)} so {@code editMessage(..).setComponents().queue()} works.
     */
    public static MessageEditCallbackAction stubEdit(IMessageEditCallback event) {
        MessageEditCallbackAction action = mock(MessageEditCallbackAction.class, RETURNS_SELF);
        when(event.editMessage(anyString())).thenReturn(action);
        when(event.deferEdit()).thenReturn(action);
        return action;
    }
}
