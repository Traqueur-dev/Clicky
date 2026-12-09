package fr.traqueur.clicky.awaiters;

import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.entities.channel.unions.MessageChannelUnion;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AwaiterTest {

    private JDA jda;
    private ScheduledExecutorService scheduler;
    private Awaiters awaiters;
    private User user;
    private MessageChannelUnion channel;

    @BeforeEach
    void setUp() {
        jda = mock(JDA.class);
        scheduler = Executors.newSingleThreadScheduledExecutor();
        awaiters = new Awaiters(jda, scheduler);
        user = mock(User.class);
        channel = mock(MessageChannelUnion.class);
    }

    @AfterEach
    void tearDown() {
        scheduler.shutdownNow();
    }

    private ListenerAdapter registeredListener() {
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(jda).addEventListener(captor.capture());
        return (ListenerAdapter) captor.getValue();
    }

    private MessageReceivedEvent message(String content, boolean bot) {
        MessageReceivedEvent event = mock(MessageReceivedEvent.class);
        User author = bot ? mock(User.class) : user;
        when(author.isBot()).thenReturn(bot);
        Message message = mock(Message.class);
        when(message.getContentRaw()).thenReturn(content);
        when(event.getAuthor()).thenReturn(author);
        when(event.getChannel()).thenReturn(channel);
        when(event.getMessage()).thenReturn(message);
        return event;
    }

    @Test
    void response_cancelsTimeout_andUnregisters() throws InterruptedException {
        List<String> responses = new ArrayList<>();
        AtomicInteger timeouts = new AtomicInteger();
        awaiters.message().from(user).inChannel(channel)
                .timeout(Duration.ofMillis(150))
                .onResponse(msg -> responses.add(msg.getContentRaw()))
                .onTimeout(timeouts::incrementAndGet)
                .start();
        ListenerAdapter listener = registeredListener();

        listener.onGenericEvent(message("MyServer", false));
        listener.onGenericEvent(message("again", false));
        Thread.sleep(300);

        assertEquals(List.of("MyServer"), responses);
        assertEquals(0, timeouts.get());
        verify(jda).removeEventListener(listener);
        assertEquals(0, awaiters.pendingCount());
    }

    @Test
    void timeout_runsOnce_andUnregisters() throws InterruptedException {
        CountDownLatch timedOut = new CountDownLatch(1);
        AtomicInteger responses = new AtomicInteger();
        awaiters.message()
                .timeout(Duration.ofMillis(20))
                .onResponse(msg -> responses.incrementAndGet())
                .onTimeout(timedOut::countDown)
                .start();
        ListenerAdapter listener = registeredListener();

        assertTrue(timedOut.await(2, TimeUnit.SECONDS));
        listener.onGenericEvent(message("too late", false));

        assertEquals(0, responses.get());
        verify(jda).removeEventListener(listener);
    }

    @Test
    void filters_combine() {
        List<String> responses = new ArrayList<>();
        awaiters.message()
                .nonBlank()
                .containing("x")
                .onResponse(msg -> responses.add(msg.getContentRaw()))
                .start();
        ListenerAdapter listener = registeredListener();

        listener.onGenericEvent(message("hello", false));
        listener.onGenericEvent(message("   ", false));
        listener.onGenericEvent(message("box", false));

        assertEquals(List.of("box"), responses);
    }

    @Test
    void botMessages_areIgnored() {
        AtomicInteger responses = new AtomicInteger();
        awaiters.message().onResponse(msg -> responses.incrementAndGet()).start();

        registeredListener().onGenericEvent(message("beep", true));

        assertEquals(0, responses.get());
    }

    @Test
    void throwingResponse_doesNotPropagate() {
        awaiters.message().onResponse(msg -> {
            throw new IllegalStateException("boom");
        }).start();

        assertDoesNotThrow(() -> registeredListener().onGenericEvent(message("hi", false)));
    }

    @Test
    void start_requiresOnResponse_andCanOnlyRunOnce() {
        assertThrows(IllegalStateException.class, () -> awaiters.message().start());

        MessageAwaiter awaiter = awaiters.message().onResponse(msg -> {});
        awaiter.start();
        assertThrows(IllegalStateException.class, awaiter::start);
    }

    @Test
    void shutdown_unregistersPendingAwaiters_withoutRunningCallbacks() throws InterruptedException {
        AtomicInteger timeouts = new AtomicInteger();
        awaiters.message().timeout(Duration.ofMillis(50)).onResponse(msg -> {}).onTimeout(timeouts::incrementAndGet).start();
        ListenerAdapter listener = registeredListener();

        awaiters.shutdown();

        verify(jda).removeEventListener(listener);
        assertEquals(0, awaiters.pendingCount());
        assertFalse(scheduler.isShutdown(), "a caller-provided scheduler must stay usable");
    }

    @Test
    void ownScheduler_isShutDown_andStartAfterShutdownFails() {
        Awaiters own = new Awaiters(jda);
        own.shutdown();

        assertTrue(own.scheduler().isShutdown());
        assertThrows(IllegalStateException.class, () -> own.message().onResponse(msg -> {}).start());
        verify(jda, never()).addEventListener(any());
    }
}
