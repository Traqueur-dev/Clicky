package fr.traqueur.clicky.selects;

import net.dv8tion.jda.api.components.selections.StringSelectMenu;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SelectMenuBuilderTest {

    private Selects selects;

    @BeforeEach
    void setUp() {
        selects = new Selects();
    }

    @Test
    void build_createsMenuWithCorrectId() {
        SelectMenuBuilder.BuiltSelectMenu<String> menu = selects.<String>create("test-menu", ctx -> {})
                .codec(s -> s, s -> s)
                .option("Option 1", "value1")
                .build();

        assertEquals("test-menu", menu.id());
    }

    @Test
    void build_throwsWithoutOptions() {
        SelectMenuBuilder<String> builder = selects.<String>create("test-menu", ctx -> {})
                .codec(s -> s, s -> s);

        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    void build_throwsWithoutCodec() {
        SelectMenuBuilder<String> builder = selects.<String>create("test-menu", ctx -> {})
                .option("Option 1", "value1");

        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    void placeholder_setsPlaceholder() {
        SelectMenuBuilder.BuiltSelectMenu<String> menu = selects.<String>create("test", ctx -> {})
                .codec(s -> s, s -> s)
                .placeholder("Choose an option...")
                .option("Option", "value")
                .build();

        assertEquals("Choose an option...", menu.placeholder());
    }

    @Test
    void minValues_setsMinValues() {
        SelectMenuBuilder.BuiltSelectMenu<String> menu = selects.<String>create("test", ctx -> {})
                .codec(s -> s, s -> s)
                .minValues(2)
                .maxValues(3)
                .option("A", "a")
                .option("B", "b")
                .option("C", "c")
                .build();

        assertEquals(2, menu.minValues());
    }

    @Test
    void maxValues_setsMaxValues() {
        SelectMenuBuilder.BuiltSelectMenu<String> menu = selects.<String>create("test", ctx -> {})
                .codec(s -> s, s -> s)
                .maxValues(3)
                .option("A", "a")
                .option("B", "b")
                .option("C", "c")
                .build();

        assertEquals(3, menu.maxValues());
    }

    @Test
    void range_setsBothMinAndMax() {
        SelectMenuBuilder.BuiltSelectMenu<String> menu = selects.<String>create("test", ctx -> {})
                .codec(s -> s, s -> s)
                .range(1, 3)
                .option("A", "a")
                .option("B", "b")
                .option("C", "c")
                .build();

        assertEquals(1, menu.minValues());
        assertEquals(3, menu.maxValues());
    }

    @Test
    void multiple_setsMaxToOptionCount() {
        SelectMenuBuilder.BuiltSelectMenu<String> menu = selects.<String>create("test", ctx -> {})
                .codec(s -> s, s -> s)
                .multiple()
                .option("A", "a")
                .option("B", "b")
                .option("C", "c")
                .build();

        assertEquals(3, menu.maxValues());
    }

    @Test
    void disabled_setsDisabled() {
        SelectMenuBuilder.BuiltSelectMenu<String> menu = selects.<String>create("test", ctx -> {})
                .codec(s -> s, s -> s)
                .disabled(true)
                .option("Option", "value")
                .build();

        assertTrue(menu.disabled());
    }

    @Test
    void option_addsOption() {
        SelectMenuBuilder.BuiltSelectMenu<String> menu = selects.<String>create("test", ctx -> {})
                .codec(s -> s, s -> s)
                .option("Label", "value")
                .build();

        assertEquals(1, menu.options().size());
        assertEquals("Label", menu.options().get(0).label());
        assertEquals("value", menu.options().get(0).value());
    }

    @Test
    void option_withEmoji() {
        SelectMenuBuilder.BuiltSelectMenu<String> menu = selects.<String>create("test", ctx -> {})
                .codec(s -> s, s -> s)
                .option("🎮", "Gamer", "gamer")
                .build();

        assertEquals("🎮", menu.options().get(0).emoji());
        assertEquals("Gamer", menu.options().get(0).label());
    }

    @Test
    void optionWithDescription_addsDescription() {
        SelectMenuBuilder.BuiltSelectMenu<String> menu = selects.<String>create("test", ctx -> {})
                .codec(s -> s, s -> s)
                .optionWithDescription("Gamer", "For gaming fans", "gamer")
                .build();

        assertEquals("For gaming fans", menu.options().get(0).description());
    }

    @Test
    void option_withEmojiAndDescription() {
        SelectMenuBuilder.BuiltSelectMenu<String> menu = selects.<String>create("test", ctx -> {})
                .codec(s -> s, s -> s)
                .option("🎮", "Gamer", "For gaming fans", "gamer")
                .build();

        assertEquals("🎮", menu.options().get(0).emoji());
        assertEquals("Gamer", menu.options().get(0).label());
        assertEquals("For gaming fans", menu.options().get(0).description());
    }

    @Test
    void option_withSelectOption() {
        SelectOption<String> option = SelectOption.withEmoji("🎮", "Gamer", "gamer").asDefault();

        SelectMenuBuilder.BuiltSelectMenu<String> menu = selects.<String>create("test", ctx -> {})
                .codec(s -> s, s -> s)
                .option(option)
                .build();

        assertTrue(menu.options().get(0).isDefault());
    }

    @Test
    void toMenu_createsValidJdaMenu() {
        SelectMenuBuilder.BuiltSelectMenu<String> builtMenu = selects.<String>create("roles", ctx -> {})
                .codec(s -> s, s -> s)
                .placeholder("Select a role")
                .option("🎮", "Gamer", "gamer")
                .option("🎨", "Artist", "artist")
                .build();

        StringSelectMenu menu = builtMenu.toMenu();

        assertEquals("roles", menu.getCustomId());
        assertEquals("Select a role", menu.getPlaceholder());
        assertEquals(2, menu.getOptions().size());
    }

    @Test
    void toMenu_withEnumCodec() {
        SelectMenuBuilder.BuiltSelectMenu<TestEnum> builtMenu = selects.<TestEnum>create("enum-menu", ctx -> {})
                .codec(Enum::name, TestEnum::valueOf)
                .option("Option A", TestEnum.OPTION_A)
                .option("Option B", TestEnum.OPTION_B)
                .build();

        StringSelectMenu menu = builtMenu.toMenu();

        assertEquals(2, menu.getOptions().size());
        assertEquals("OPTION_A", menu.getOptions().get(0).getValue());
        assertEquals("OPTION_B", menu.getOptions().get(1).getValue());
    }

    @Test
    void fromEnum_generatesOptions() {
        SelectMenuBuilder.BuiltSelectMenu<TestEnum> builtMenu = selects.<TestEnum>create("enum-menu", ctx -> {})
                .codec(Enum::name, TestEnum::valueOf)
                .fromEnum(TestEnum.class, TestEnum::name)
                .build();

        assertEquals(2, builtMenu.options().size());
    }

    @Test
    void fromEnum_withEmoji() {
        SelectMenuBuilder.BuiltSelectMenu<TestEnum> builtMenu = selects.<TestEnum>create("enum-menu", ctx -> {})
                .codec(Enum::name, TestEnum::valueOf)
                .fromEnum(TestEnum.class, e -> "🔹", TestEnum::name)
                .build();

        assertEquals("🔹", builtMenu.options().get(0).emoji());
    }

    enum TestEnum {
        OPTION_A, OPTION_B
    }
}