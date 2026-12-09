package fr.traqueur.clicky.embeds;

import net.dv8tion.jda.api.entities.MessageEmbed;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class ClickyEmbedTest {

    @Test
    void create_returnsNewInstance() {
        ClickyEmbed embed = ClickyEmbed.create();
        assertNotNull(embed);
    }

    @Test
    void title_setsTitle() {
        MessageEmbed embed = ClickyEmbed.create()
                .title("My Title")
                .build();

        assertEquals("My Title", embed.getTitle());
    }

    @Test
    void title_withUrl() {
        MessageEmbed embed = ClickyEmbed.create()
                .title("My Title", "https://example.com")
                .build();

        assertEquals("My Title", embed.getTitle());
        assertEquals("https://example.com", embed.getUrl());
    }

    @Test
    void title_withFormatting() {
        MessageEmbed embed = ClickyEmbed.create()
                .titleFormat("Hello %s!", "World")
                .build();

        assertEquals("Hello World!", embed.getTitle());
    }

    @Test
    void description_setsDescription() {
        MessageEmbed embed = ClickyEmbed.create()
                .description("My description")
                .build();

        assertEquals("My description", embed.getDescription());
    }

    @Test
    void description_withFormatting() {
        MessageEmbed embed = ClickyEmbed.create()
                .descriptionFormat("Count: %d", 42)
                .build();

        assertEquals("Count: 42", embed.getDescription());
    }

    @Test
    void appendDescription_appendsContent() {
        MessageEmbed embed = ClickyEmbed.create()
                .description("First")
                .appendDescription(" Second")
                .build();

        assertEquals("First Second", embed.getDescription());
    }

    @Test
    void color_withColorObject() {
        MessageEmbed embed = ClickyEmbed.create()
                .color(Color.RED)
                .description("test")
                .build();

        assertEquals(Color.RED.getRGB(), embed.getColorRaw());
    }

    @Test
    void color_withRgbInt() {
        MessageEmbed embed = ClickyEmbed.create()
                .color(0x5865F2)
                .description("test")
                .build();

        assertEquals(0x5865F2, embed.getColorRaw());
    }

    @Test
    void color_withHexString() {
        MessageEmbed embed = ClickyEmbed.create()
                .color("#5865F2")
                .description("test")
                .build();

        assertEquals(0x5865F2, embed.getColorRaw());
    }

    @Test
    void color_withHexStringNoHash() {
        MessageEmbed embed = ClickyEmbed.create()
                .color("5865F2")
                .description("test")
                .build();

        assertEquals(0x5865F2, embed.getColorRaw());
    }

    @Test
    void colorSuccess_setsGreen() {
        MessageEmbed embed = ClickyEmbed.create()
                .colorSuccess()
                .description("test")
                .build();

        assertEquals(0x57F287, embed.getColorRaw());
    }

    @Test
    void colorError_setsRed() {
        MessageEmbed embed = ClickyEmbed.create()
                .colorError()
                .description("test")
                .build();

        assertEquals(0xED4245, embed.getColorRaw());
    }

    @Test
    void colorWarning_setsYellow() {
        MessageEmbed embed = ClickyEmbed.create()
                .colorWarning()
                .description("test")
                .build();

        assertEquals(0xFEE75C, embed.getColorRaw());
    }

    @Test
    void colorInfo_setsBlurple() {
        MessageEmbed embed = ClickyEmbed.create()
                .colorInfo()
                .description("test")
                .build();

        assertEquals(0x5865F2, embed.getColorRaw());
    }

    @Test
    void field_addsField() {
        MessageEmbed embed = ClickyEmbed.create()
                .field("Name", "Value")
                .build();

        assertEquals(1, embed.getFields().size());
        assertEquals("Name", embed.getFields().get(0).getName());
        assertEquals("Value", embed.getFields().get(0).getValue());
        assertFalse(embed.getFields().get(0).isInline());
    }

    @Test
    void field_withInline() {
        MessageEmbed embed = ClickyEmbed.create()
                .field("Name", "Value", true)
                .build();

        assertTrue(embed.getFields().get(0).isInline());
    }

    @Test
    void fieldInline_setsInlineTrue() {
        MessageEmbed embed = ClickyEmbed.create()
                .fieldInline("Name", "Value")
                .build();

        assertTrue(embed.getFields().get(0).isInline());
    }

    @Test
    void fieldsInline_addsMultipleFields() {
        MessageEmbed embed = ClickyEmbed.create()
                .fieldsInline("Name1", "Value1", "Name2", "Value2", "Name3", "Value3")
                .build();

        assertEquals(3, embed.getFields().size());
        assertTrue(embed.getFields().get(0).isInline());
        assertTrue(embed.getFields().get(1).isInline());
        assertTrue(embed.getFields().get(2).isInline());
    }

    @Test
    void fieldsInline_throwsOnOddCount() {
        assertThrows(IllegalArgumentException.class, () ->
                ClickyEmbed.create().fieldsInline("Name1", "Value1", "Name2")
        );
    }

    @Test
    void author_setsAuthor() {
        MessageEmbed embed = ClickyEmbed.create()
                .author("Author Name")
                .description("test")
                .build();

        assertNotNull(embed.getAuthor());
        assertEquals("Author Name", embed.getAuthor().getName());
    }

    @Test
    void author_withUrl() {
        MessageEmbed embed = ClickyEmbed.create()
                .author("Author", "https://example.com")
                .description("test")
                .build();

        assertEquals("https://example.com", embed.getAuthor().getUrl());
    }

    @Test
    void author_withIconUrl() {
        MessageEmbed embed = ClickyEmbed.create()
                .author("Author", "https://example.com", "https://example.com/icon.png")
                .description("test")
                .build();

        assertEquals("https://example.com/icon.png", embed.getAuthor().getIconUrl());
    }

    @Test
    void footer_setsFooter() {
        MessageEmbed embed = ClickyEmbed.create()
                .footer("Footer text")
                .description("test")
                .build();

        assertNotNull(embed.getFooter());
        assertEquals("Footer text", embed.getFooter().getText());
    }

    @Test
    void footer_withIconUrl() {
        MessageEmbed embed = ClickyEmbed.create()
                .footer("Footer", "https://example.com/icon.png")
                .description("test")
                .build();

        assertEquals("https://example.com/icon.png", embed.getFooter().getIconUrl());
    }

    @Test
    void footer_withFormatting() {
        MessageEmbed embed = ClickyEmbed.create()
                .footerFormat("Page %d of %d", 1, 5)
                .description("test")
                .build();

        assertEquals("Page 1 of 5", embed.getFooter().getText());
    }

    @Test
    void thumbnail_setsThumbnail() {
        MessageEmbed embed = ClickyEmbed.create()
                .thumbnail("https://example.com/thumb.png")
                .description("test")
                .build();

        assertNotNull(embed.getThumbnail());
        assertEquals("https://example.com/thumb.png", embed.getThumbnail().getUrl());
    }

    @Test
    void image_setsImage() {
        MessageEmbed embed = ClickyEmbed.create()
                .image("https://example.com/image.png")
                .description("test")
                .build();

        assertNotNull(embed.getImage());
        assertEquals("https://example.com/image.png", embed.getImage().getUrl());
    }

    @Test
    void timestampNow_setsTimestamp() {
        Instant before = Instant.now();
        MessageEmbed embed = ClickyEmbed.create()
                .timestampNow()
                .description("test")
                .build();
        Instant after = Instant.now();

        assertNotNull(embed.getTimestamp());
        assertFalse(embed.getTimestamp().toInstant().isBefore(before));
        assertFalse(embed.getTimestamp().toInstant().isAfter(after));
    }

    @Test
    void fluent_chainingWorks() {
        MessageEmbed embed = ClickyEmbed.create()
                .title("Title")
                .description("Description")
                .colorSuccess()
                .author("Author")
                .footer("Footer")
                .thumbnail("https://example.com/thumb.png")
                .field("Field 1", "Value 1")
                .fieldInline("Field 2", "Value 2")
                .timestampNow()
                .build();

        assertEquals("Title", embed.getTitle());
        assertEquals("Description", embed.getDescription());
        assertEquals(0x57F287, embed.getColorRaw());
        assertNotNull(embed.getAuthor());
        assertNotNull(embed.getFooter());
        assertNotNull(embed.getThumbnail());
        assertEquals(2, embed.getFields().size());
        assertNotNull(embed.getTimestamp());
    }

    @Test
    void toBuilder_returnsEmbedBuilder() {
        assertNotNull(ClickyEmbed.create().toBuilder());
    }
}