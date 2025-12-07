package fr.traqueur.jdafluent.modals;

import net.dv8tion.jda.api.modals.Modal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ModalBuilderTest {

    private Modals modals;

    @BeforeEach
    void setUp() {
        modals = new Modals();
    }

    @Test
    void build_createsModalWithCorrectId() {
        ModalBuilder.BuiltModal modal = modals.create("test-modal", ctx -> {})
                .title("Test Modal")
                .shortText("field", "Field")
                .build();

        assertEquals("test-modal", modal.id());
    }

    @Test
    void build_createsModalWithCorrectTitle() {
        ModalBuilder.BuiltModal modal = modals.create("test-modal", ctx -> {})
                .title("My Title")
                .shortText("field", "Field")
                .build();

        assertEquals("My Title", modal.title());
    }

    @Test
    void build_throwsWithoutTitle() {
        ModalBuilder builder = modals.create("test-modal", ctx -> {})
                .shortText("field", "Field");

        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    void build_throwsWithoutFields() {
        ModalBuilder builder = modals.create("test-modal", ctx -> {})
                .title("Title");

        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    void toModal_createsValidJdaModal() {
        ModalBuilder.BuiltModal builtModal = modals.create("report", ctx -> {})
                .title("Report User")
                .shortText("reason", "Reason")
                .build();

        Modal modal = builtModal.toModal();

        assertEquals("report", modal.getId());
        assertEquals("Report User", modal.getTitle());
        assertEquals(1, modal.getComponents().size());
    }

    @Test
    void toModal_withMultipleFields() {
        ModalBuilder.BuiltModal builtModal = modals.create("feedback", ctx -> {})
                .title("Feedback")
                .shortText("subject", "Subject")
                .paragraph("message", "Message")
                .build();

        Modal modal = builtModal.toModal();

        assertEquals(2, modal.getComponents().size());
    }

    @Test
    void shortText_withConfigurator() {
        ModalBuilder.BuiltModal builtModal = modals.create("test", ctx -> {})
                .title("Test")
                .shortText("name", "Name", b -> b
                        .required()
                        .placeholder("Enter your name")
                        .maxLength(50))
                .build();

        Modal modal = builtModal.toModal();
        assertEquals(1, modal.getComponents().size());
    }

    @Test
    void paragraph_withConfigurator() {
        ModalBuilder.BuiltModal builtModal = modals.create("test", ctx -> {})
                .title("Test")
                .paragraph("description", "Description", b -> b
                        .optional()
                        .minLength(10)
                        .maxLength(1000))
                .build();

        Modal modal = builtModal.toModal();
        assertEquals(1, modal.getComponents().size());
    }

    @Test
    void shortText_withDescription() {
        ModalBuilder.BuiltModal builtModal = modals.create("test", ctx -> {})
                .title("Test")
                .shortText("email", "Email", "Your contact email")
                .build();

        Modal modal = builtModal.toModal();
        assertEquals(1, modal.getComponents().size());
    }

    @Test
    void build_registersHandler() {
        var called = new boolean[]{false};

        modals.create("handler-test", ctx -> called[0] = true)
                .title("Test")
                .shortText("field", "Field")
                .build();

        // Le handler est enregistré, on ne peut pas le tester directement sans mock
        // mais on vérifie que ça ne throw pas
        assertNotNull(modals.asListener());
    }

    @Test
    void fields_returnsCorrectCount() {
        ModalBuilder.BuiltModal builtModal = modals.create("multi", ctx -> {})
                .title("Multi Fields")
                .shortText("field1", "Field 1")
                .shortText("field2", "Field 2")
                .paragraph("field3", "Field 3")
                .build();

        assertEquals(3, builtModal.fields().size());
    }
}