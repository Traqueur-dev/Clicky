package fr.traqueur.jdafluent.embeds;

import net.dv8tion.jda.api.entities.MessageEmbed;
import org.junit.jupiter.api.Test;

import java.awt.*;

import static org.junit.jupiter.api.Assertions.*;

class EmbedTemplateTest {

    // Helper pour comparer les couleurs sans alpha
    private void assertColorEquals(int expected, int actual) {
        assertEquals(expected & 0xFFFFFF, actual & 0xFFFFFF);
    }

    @Test
    void builder_createsTemplate() {
        EmbedTemplate template = EmbedTemplate.builder().build();
        assertNotNull(template);
    }

    @Test
    void success_createsGreenTemplate() {
        EmbedTemplate template = EmbedTemplate.success();
        MessageEmbed embed = template.newEmbed().description("test").build();

        assertColorEquals(0x57F287, embed.getColorRaw());
    }

    @Test
    void error_createsRedTemplate() {
        EmbedTemplate template = EmbedTemplate.error();
        MessageEmbed embed = template.newEmbed().description("test").build();

        assertColorEquals(0xED4245, embed.getColorRaw());
    }

    @Test
    void warning_createsYellowTemplate() {
        EmbedTemplate template = EmbedTemplate.warning();
        MessageEmbed embed = template.newEmbed().description("test").build();

        assertColorEquals(0xFEE75C, embed.getColorRaw());
    }

    @Test
    void info_createsBlurpleTemplate() {
        EmbedTemplate template = EmbedTemplate.info();
        MessageEmbed embed = template.newEmbed().description("test").build();

        assertColorEquals(0x5865F2, embed.getColorRaw());
    }

    @Test
    void color_withColorObject() {
        EmbedTemplate template = EmbedTemplate.builder()
                .color(Color.BLUE)
                .build();

        MessageEmbed embed = template.newEmbed().description("test").build();
        assertColorEquals(Color.BLUE.getRGB(), embed.getColorRaw());
    }

    @Test
    void color_withRgbInt() {
        EmbedTemplate template = EmbedTemplate.builder()
                .color(0xFF5733)
                .build();

        MessageEmbed embed = template.newEmbed().description("test").build();
        assertColorEquals(0xFF5733, embed.getColorRaw());
    }

    @Test
    void color_withHexString() {
        EmbedTemplate template = EmbedTemplate.builder()
                .color("#FF5733")
                .build();

        MessageEmbed embed = template.newEmbed().description("test").build();
        assertColorEquals(0xFF5733, embed.getColorRaw());
    }

    @Test
    void footer_setsFooter() {
        EmbedTemplate template = EmbedTemplate.builder()
                .footer("My Bot")
                .build();

        MessageEmbed embed = template.newEmbed().description("test").build();
        assertNotNull(embed.getFooter());
        assertEquals("My Bot", embed.getFooter().getText());
    }

    @Test
    void footer_withIcon() {
        EmbedTemplate template = EmbedTemplate.builder()
                .footer("My Bot", "https://example.com/icon.png")
                .build();

        MessageEmbed embed = template.newEmbed().description("test").build();
        assertEquals("https://example.com/icon.png", embed.getFooter().getIconUrl());
    }

    @Test
    void author_setsAuthor() {
        EmbedTemplate template = EmbedTemplate.builder()
                .author("Bot Name")
                .build();

        MessageEmbed embed = template.newEmbed().description("test").build();
        assertNotNull(embed.getAuthor());
        assertEquals("Bot Name", embed.getAuthor().getName());
    }

    @Test
    void author_withUrl() {
        EmbedTemplate template = EmbedTemplate.builder()
                .author("Bot Name", "https://example.com")
                .build();

        MessageEmbed embed = template.newEmbed().description("test").build();
        assertEquals("https://example.com", embed.getAuthor().getUrl());
    }

    @Test
    void author_withIcon() {
        EmbedTemplate template = EmbedTemplate.builder()
                .author("Bot Name", "https://example.com", "https://example.com/icon.png")
                .build();

        MessageEmbed embed = template.newEmbed().description("test").build();
        assertEquals("https://example.com/icon.png", embed.getAuthor().getIconUrl());
    }

    @Test
    void thumbnail_setsThumbnail() {
        EmbedTemplate template = EmbedTemplate.builder()
                .thumbnail("https://example.com/thumb.png")
                .build();

        MessageEmbed embed = template.newEmbed().description("test").build();
        assertNotNull(embed.getThumbnail());
        assertEquals("https://example.com/thumb.png", embed.getThumbnail().getUrl());
    }

    @Test
    void timestampNow_setsTimestamp() {
        EmbedTemplate template = EmbedTemplate.builder()
                .timestampNow()
                .build();

        MessageEmbed embed = template.newEmbed().description("test").build();
        assertNotNull(embed.getTimestamp());
    }

    @Test
    void newEmbed_appliesAllStyles() {
        EmbedTemplate template = EmbedTemplate.builder()
                .color(0x5865F2)
                .footer("Footer", "https://example.com/footer.png")
                .author("Author", "https://example.com", "https://example.com/author.png")
                .thumbnail("https://example.com/thumb.png")
                .timestampNow()
                .build();

        MessageEmbed embed = template.newEmbed().description("test").build();

        assertColorEquals(0x5865F2, embed.getColorRaw());
        assertNotNull(embed.getFooter());
        assertNotNull(embed.getAuthor());
        assertNotNull(embed.getThumbnail());
        assertNotNull(embed.getTimestamp());
    }

    @Test
    void withTitle_createsEmbedWithTitle() {
        EmbedTemplate template = EmbedTemplate.success();
        MessageEmbed embed = template.withTitle("My Title").description("test").build();

        assertEquals("My Title", embed.getTitle());
        assertColorEquals(0x57F287, embed.getColorRaw());
    }

    @Test
    void withTitle_andDescription() {
        EmbedTemplate template = EmbedTemplate.error();
        MessageEmbed embed = template.withTitle("Error", "Something went wrong").build();

        assertEquals("Error", embed.getTitle());
        assertEquals("Something went wrong", embed.getDescription());
        assertColorEquals(0xED4245, embed.getColorRaw());
    }

    @Test
    void withDescription_createsEmbedWithDescription() {
        EmbedTemplate template = EmbedTemplate.info();
        MessageEmbed embed = template.withDescription("Info message").build();

        assertEquals("Info message", embed.getDescription());
        assertColorEquals(0x5865F2, embed.getColorRaw());
    }

    @Test
    void newEmbed_canBeCustomizedFurther() {
        EmbedTemplate template = EmbedTemplate.builder()
                .color(0x5865F2)
                .footer("Base Footer")
                .build();

        MessageEmbed embed = template.newEmbed()
                .title("Custom Title")
                .description("Custom Description")
                .field("Field", "Value")
                .build();

        assertEquals("Custom Title", embed.getTitle());
        assertEquals("Custom Description", embed.getDescription());
        assertEquals("Base Footer", embed.getFooter().getText());
        assertEquals(1, embed.getFields().size());
    }

    @Test
    void fluentEmbed_fromTemplate() {
        EmbedTemplate template = EmbedTemplate.success();
        FluentEmbed embed = FluentEmbed.from(template);

        MessageEmbed built = embed.description("test").build();
        assertColorEquals(0x57F287, built.getColorRaw());
    }
}