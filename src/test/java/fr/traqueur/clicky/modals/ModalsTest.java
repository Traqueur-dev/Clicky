package fr.traqueur.clicky.modals;

import fr.traqueur.clicky.InteractionMessages;
import fr.traqueur.clicky.Mocks;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.events.interaction.ModalInteractionEvent;
import net.dv8tion.jda.api.interactions.modals.ModalMapping;
import net.dv8tion.jda.api.requests.restaction.interactions.MessageEditCallbackAction;
import net.dv8tion.jda.api.requests.restaction.interactions.ReplyCallbackAction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ModalsTest {

    private Modals modals;

    @BeforeEach
    void setUp() {
        modals = new Modals();
    }

    private static ModalInteractionEvent submit(String modalId, String fieldId, String value) {
        ModalInteractionEvent event = mock(ModalInteractionEvent.class);
        when(event.getModalId()).thenReturn(modalId);
        ModalMapping mapping = mock(ModalMapping.class);
        when(mapping.getCustomId()).thenReturn(fieldId);
        when(mapping.getAsString()).thenReturn(value);
        when(event.getValues()).thenReturn(List.of(mapping));
        Mocks.stubReply(event);
        return event;
    }

    @Test
    void handle_passesSubmittedValues() {
        AtomicReference<String> reason = new AtomicReference<>();
        modals.create("report", ctx -> reason.set(ctx.get("reason")))
                .title("Report User")
                .shortText("reason", "Reason")
                .build();

        modals.handle(submit("report", "reason", "Spam"));

        assertEquals("Spam", reason.get());
    }

    @Test
    void handle_unknownModal_answersExpired() {
        ModalInteractionEvent event = submit("nope", "f", "v");

        modals.handle(event);

        verify(event).reply(InteractionMessages.defaults().expired());
    }

    @Test
    void handle_throwingHandler_answersError() {
        modals.create("boom", ctx -> ctx.get("missing-field"))
                .title("Boom")
                .shortText("field", "Field")
                .build();
        ModalInteractionEvent event = submit("boom", "field", "x");

        assertDoesNotThrow(() -> modals.handle(event));
        verify(event).reply(InteractionMessages.defaults().error());
    }

    @Test
    void build_rejectsTitleOver45Characters_andDoesNotRegister() {
        ModalBuilder builder = modals.create("long", ctx -> fail("should not be registered"))
                .title("x".repeat(46))
                .shortText("f", "F");

        assertThrows(IllegalStateException.class, builder::build);
        ModalInteractionEvent event = submit("long", "f", "v");
        modals.handle(event);
        verify(event).reply(InteractionMessages.defaults().expired());
    }

    @Test
    void unregister_removesHandler() {
        modals.create("tmp", ctx -> {}).title("T").shortText("f", "F").build();

        assertTrue(modals.unregister("tmp"));
        assertFalse(modals.unregister("tmp"));
    }

    @Test
    void acknowledge_fromComponent_defersEdit() {
        ModalInteractionEvent event = mock(ModalInteractionEvent.class);
        when(event.getMessage()).thenReturn(mock(Message.class));
        when(event.deferEdit()).thenReturn(mock(MessageEditCallbackAction.class));

        new ModalContext(event, ModalData.from(List.of())).acknowledge();

        verify(event).deferEdit();
        verify(event, never()).deferReply(anyBoolean());
    }

    @Test
    void acknowledge_fromSlashCommand_defersEphemeralReply() {
        ModalInteractionEvent event = mock(ModalInteractionEvent.class);
        when(event.getMessage()).thenReturn(null);
        when(event.deferReply(true)).thenReturn(mock(ReplyCallbackAction.class));

        new ModalContext(event, ModalData.from(List.of())).acknowledge();

        verify(event).deferReply(true);
        verify(event, never()).deferEdit();
    }

    @Test
    void modalData_fieldIdsAreImmutable() {
        ModalData data = ModalData.from(List.of());

        assertThrows(UnsupportedOperationException.class, () -> data.fieldIds().add("x"));
    }

    @Test
    void textInputDescription_isKept() {
        ModalBuilder.BuiltModal modal = modals.create("desc", ctx -> {})
                .title("Contact")
                .shortText("email", "Email", b -> b.description("We never share it"))
                .build();

        assertEquals(1, modal.toModal().getComponents().size());
    }
}
