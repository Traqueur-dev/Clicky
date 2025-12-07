package fr.traqueur.jdafluent.modals;

import net.dv8tion.jda.api.components.textinput.TextInput;
import net.dv8tion.jda.api.components.textinput.TextInputStyle;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TextInputBuilderTest {

    @Test
    void shortText_createsShortStyle() {
        TextInputBuilder builder = TextInputBuilder.shortText("field-id", "Field Label");
        TextInput input = builder.build();

        assertEquals("field-id", input.getCustomId());
        assertEquals(TextInputStyle.SHORT, input.getStyle());
    }

    @Test
    void paragraph_createsParagraphStyle() {
        TextInputBuilder builder = TextInputBuilder.paragraph("field-id", "Field Label");
        TextInput input = builder.build();

        assertEquals("field-id", input.getCustomId());
        assertEquals(TextInputStyle.PARAGRAPH, input.getStyle());
    }

    @Test
    void getLabel_returnsLabel() {
        TextInputBuilder builder = TextInputBuilder.shortText("id", "My Label");

        assertEquals("My Label", builder.getLabel());
    }

    @Test
    void required_setsRequired() {
        TextInputBuilder builder = TextInputBuilder.shortText("id", "Label").required();
        TextInput input = builder.build();

        assertTrue(input.isRequired());
    }

    @Test
    void optional_setsNotRequired() {
        TextInputBuilder builder = TextInputBuilder.shortText("id", "Label").optional();
        TextInput input = builder.build();

        assertFalse(input.isRequired());
    }

    @Test
    void placeholder_setsPlaceholder() {
        TextInputBuilder builder = TextInputBuilder.shortText("id", "Label")
                .placeholder("Enter something...");
        TextInput input = builder.build();

        assertEquals("Enter something...", input.getPlaceHolder());
    }

    @Test
    void defaultValue_setsValue() {
        TextInputBuilder builder = TextInputBuilder.shortText("id", "Label")
                .defaultValue("Default text");
        TextInput input = builder.build();

        assertEquals("Default text", input.getValue());
    }

    @Test
    void minLength_setsMinLength() {
        TextInputBuilder builder = TextInputBuilder.shortText("id", "Label")
                .minLength(10);
        TextInput input = builder.build();

        assertEquals(10, input.getMinLength());
    }

    @Test
    void maxLength_setsMaxLength() {
        TextInputBuilder builder = TextInputBuilder.shortText("id", "Label")
                .maxLength(100);
        TextInput input = builder.build();

        assertEquals(100, input.getMaxLength());
    }

    @Test
    void length_setsBothMinAndMax() {
        TextInputBuilder builder = TextInputBuilder.shortText("id", "Label")
                .length(5, 50);
        TextInput input = builder.build();

        assertEquals(5, input.getMinLength());
        assertEquals(50, input.getMaxLength());
    }

    @Test
    void fluent_chainingWorks() {
        TextInput input = TextInputBuilder.paragraph("reason", "Reason")
                .required()
                .placeholder("Explain...")
                .minLength(20)
                .maxLength(500)
                .build();

        assertEquals("reason", input.getCustomId());
        assertEquals(TextInputStyle.PARAGRAPH, input.getStyle());
        assertTrue(input.isRequired());
        assertEquals("Explain...", input.getPlaceHolder());
        assertEquals(20, input.getMinLength());
        assertEquals(500, input.getMaxLength());
    }
}