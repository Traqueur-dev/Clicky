# Clicky

A fluent API for JDA interactions - buttons, modals, select menus, panels, and more.

Requires Java 21 and JDA 6.

https://github.com/user-attachments/assets/b5862977-d398-489e-9ccc-717078bc790a

---

## Installation

### Gradle (Kotlin DSL)

```kotlin
repositories {
    mavenCentral()
    maven("https://repo.groupez.dev/releases")
}

dependencies {
    implementation("fr.traqueur:clicky:1.0.0")
}
```

### Gradle (Groovy)

```groovy
repositories {
    mavenCentral()
    maven { url 'https://repo.groupez.dev/releases' }
}

dependencies {
    implementation 'fr.traqueur:clicky:1.0.0'
}
```

### Maven

```xml
<repository>
    <id>groupez</id>
    <url>https://repo.groupez.dev/releases</url>
</repository>

<dependency>
    <groupId>fr.traqueur</groupId>
    <artifactId>clicky</artifactId>
    <version>1.0.0</version>
</dependency>
```

## Quick Start

```java
JDA jda = JDABuilder.createDefault("TOKEN").build();
Clicky clicky = new Clicky(jda); // registers its listener on JDA

// On shutdown: removes the listener, pending awaiters and internal schedulers
clicky.shutdown();
```

## Features

### Buttons

```java
// Register a permanent button handler
ButtonFactory buyButton = clicky.buttons().register("buy", (event, data) -> {
    long productId = data.getLong(0);
    int quantity = data.getInt(1);
    // Process purchase...
    event.reply("Purchased!").setEphemeral(true).queue();
});

// Create buttons with data
channel.sendMessage("Buy this item?")
    .setComponents(ActionRow.of(
        buyButton.primary("Buy x1", productId, 1),
        buyButton.primary("Buy x10", productId, 10)
    ))
    .queue();
```

### One-Shot Buttons (auto-cleanup)

```java
// One-shot: removed after first click
Button button = clicky.buttons().oneShot(
    ButtonStyle.PRIMARY, 
    "Click me", 
    Duration.ofMinutes(5),
    event -> event.reply("Clicked!").queue()
);

// Temporary: stays active until timeout
Button temp = clicky.buttons().temporary(
    ButtonStyle.PRIMARY,
    "◀",
    Duration.ofMinutes(5),
    event -> previousPage(event)
);
```

### Button Groups (linked buttons)

```java
// When one button is clicked, all are invalidated
OneShotGroup group = clicky.buttons().group(Duration.ofMinutes(2));

channel.sendMessage("Delete this server?")
    .setComponents(ActionRow.of(
        group.danger("Yes, delete", event -> {
            deleteServer();
            event.editMessage("Deleted.").setComponents().queue();
        }),
        group.secondary("Cancel", event -> {
            event.editMessage("Cancelled.").setComponents().queue();
        })
    ))
    .queue();
```

### Dialogs (confirmations)

```java
// Simple confirmation
channel.sendMessage("Are you sure?")
    .setComponents(clicky.dialogs().confirm("Yes", Duration.ofMinutes(2), event -> {
        // Handle confirmation
        event.editMessage("Confirmed!").setComponents().queue();
    }))
    .queue();

// Dangerous action with double confirmation
channel.sendMessage("Delete all data?")
    .setComponents(clicky.dialogs().dangerConfirm("Delete", Duration.ofMinutes(1), event -> {
        deleteAllData();
        event.editMessage("All data deleted.").setComponents().queue();
    }))
    .queue();

// Typed choices
channel.sendMessage("Select difficulty:")
    .setComponents(clicky.dialogs().choices(
        Duration.ofMinutes(5),
        difficulty -> startGame(difficulty),
        Choice.of("Easy", Difficulty.EASY),
        Choice.of("Normal", Difficulty.NORMAL),
        Choice.of("Hard", Difficulty.HARD)
    ))
    .queue();
```

### Panels (permanent menus)

```java
// Create a ticket panel
Panel<TicketCategory> ticketPanel = clicky.panels()
    .<TicketCategory>choices("ticket", ctx -> {
        createTicket(ctx.event(), ctx.value());
    })
    .codec(Enum::name, TicketCategory::valueOf)
    .choice("🎫", "Support", TicketCategory.SUPPORT)
    .choice("🐛", "Bug Report", TicketCategory.BUG)
    .choice("💰", "Billing", TicketCategory.BILLING)
    .build();

// Send the panel (survives bot restarts)
channel.sendMessageEmbeds(embed)
    .setComponents(ticketPanel.toActionRows())
    .queue();
```

### Select Menus

```java
// Create a role selector
SelectMenuBuilder.BuiltSelectMenu<String> roleMenu = clicky.selects()
    .<String>create("roles", ctx -> {
        String roleId = ctx.value();
        toggleRole(ctx.member(), roleId);
        ctx.reply("Role updated!");
    })
    .codec(s -> s, s -> s)
    .placeholder("Choose your roles...")
    .multiple()
    .option("🎮", "Gamer", "gamer-role-id")
    .option("🎨", "Artist", "artist-role-id")
    .option("🎵", "Music", "music-role-id")
    .build();

channel.sendMessage("Select your roles:")
    .setComponents(ActionRow.of(roleMenu.toMenu()))
    .queue();
```

### Modals

```java
// Create a modal
ModalBuilder.BuiltModal reportModal = clicky.modals()
    .create("report", ctx -> {
        String reason = ctx.get("reason");
        String details = ctx.getOptional("details").orElse("No details");
        
        submitReport(ctx.user(), reason, details);
        ctx.reply("Report submitted!");
    })
    .title("Report User")
    .shortText("reason", "Reason", b -> b
        .required()
        .description("Shown under the label")
        .placeholder("Why are you reporting?")
        .maxLength(100))
    .paragraph("details", "Details", b -> b
        .optional()
        .placeholder("Additional information...")
        .minLength(20))
    .build();

// Show modal on button click
clicky.buttons().register("report-btn", event -> {
    reportModal.show(event);
});
```

### Awaiters (wait for responses)

```java
// Wait for a message
channel.sendMessage("Type the server name to confirm deletion:").queue();

clicky.awaiters()
    .message()
    .from(user)
    .inChannel(channel)
    .timeout(Duration.ofMinutes(1))
    .filter(msg -> !msg.getContentRaw().isBlank())
    .onResponse(msg -> {
        if (msg.getContentRaw().equals("MyServer")) {
            deleteServer();
            channel.sendMessage("Server deleted.").queue();
        } else {
            channel.sendMessage("Incorrect name, cancelled.").queue();
        }
    })
    .onTimeout(() -> channel.sendMessage("Timeout, cancelled.").queue())
    .start();

// Wait for a button click
clicky.awaiters()
    .button()
    .from(user)
    .onMessage(message)
    .timeout(Duration.ofSeconds(30))
    .disableAllOnClick()
    .onResponse(event -> {
        event.reply("You clicked: " + event.getComponentId()).queue();
    })
    .onTimeout(() -> message.editMessage("Expired").setComponents().queue())
    .start();

// Wait for a select menu
clicky.awaiters()
    .select()
    .from(user)
    .onMessage(message)
    .timeout(Duration.ofMinutes(2))
    .onResponse(event -> {
        String selected = event.getValues().get(0);
        event.reply("You selected: " + selected).queue();
    })
    .start();
```

### Embeds

```java
// Simple embed
ClickyEmbed.create()
    .title("Welcome!")
    .description("Thanks for joining our server.")
    .colorSuccess()
    .thumbnail(user.getAvatarUrl())
    .field("Member #", memberCount)
    .fieldInline("Joined", "Today")
    .fieldInline("Role", "Member")
    .footer("Enjoy your stay!")
    .timestampNow()
    .send(channel)
    .queue();

// Using templates
EmbedTemplate errorTemplate = EmbedTemplate.builder()
    .color(0xED4245)
    .footer("Error occurred")
    .timestampNow()
    .build();

errorTemplate.withTitle("Oops!")
    .description("Something went wrong: " + errorMessage)
    .send(channel)
    .queue();

// Preset templates
EmbedTemplate.success().withDescription("Operation completed!").send(channel).queue();
EmbedTemplate.error().withDescription("Something failed!").send(channel).queue();
EmbedTemplate.warning().withDescription("Be careful!").send(channel).queue();
EmbedTemplate.info().withDescription("FYI...").send(channel).queue();
```

### Expired buttons, errors and texts

Clicky always answers an interaction, so users never see Discord's *"This interaction failed"*:

- a button, select menu or modal with no active handler (expired one-shot, bot restarted without
  re-registering it, unknown ID) gets an ephemeral *"This interaction has expired."*;
- a handler that throws is logged (SLF4J logger `Clicky`) and answered with
  *"Something went wrong while handling this interaction."*

Both texts, and the default texts of dialogs, can be changed:

```java
clicky.messages(new InteractionMessages("Ce bouton a expiré.", "Une erreur est survenue."));

clicky.dialogs().texts(new DialogTexts(
        "Annuler", "Annulé.",
        "**Êtes-vous vraiment sûr ?** Cette action est irréversible.",
        "Confirmer définitivement", "Non, annuler"));
```

Builders check Discord's limits when you call `build()` (5 buttons per row, 25 per message, 25 select
options, 100-character component IDs, 45-character modal titles), so mistakes fail at startup instead of
when the message is sent. Emojis can be Unicode (`"🎫"`) or custom (`"<:name:id>"`).

## Full Example: Ticket System

```java
public class TicketSystem {
    
    private final Clicky clicky;
    private final Panel<TicketCategory> ticketPanel;
    
    public TicketSystem(JDA jda) {
        this.clicky = new Clicky(jda);
        
        this.ticketPanel = clicky.panels()
            .<TicketCategory>choices("ticket", this::handleTicketCreate)
            .codec(Enum::name, TicketCategory::valueOf)
            .choice("🎫", "General Support", TicketCategory.SUPPORT)
            .choice("🐛", "Bug Report", TicketCategory.BUG)
            .choice("💰", "Billing Issue", TicketCategory.BILLING)
            .build();
    }
    
    public void sendTicketPanel(TextChannel channel) {
        ClickyEmbed.create()
            .title("🎫 Create a Ticket")
            .description("Click the button that matches your issue.")
            .colorInfo()
            .send(channel)
            .setComponents(ticketPanel.toActionRows())
            .queue();
    }
    
    private void handleTicketCreate(PanelContext<TicketCategory> ctx) {
        TicketCategory category = ctx.value();
        Member member = ctx.member();
        
        // Create ticket channel...
        createTicketChannel(ctx.guild(), member, category).queue(channel -> {
            sendWelcomeMessage(channel, member, category);
            ctx.reply("Ticket created: " + channel.getAsMention());
        });
    }
    
    private void sendWelcomeMessage(TextChannel channel, Member member, TicketCategory category) {
        OneShotGroup actions = clicky.buttons().group(Duration.ofDays(7));
        
        ClickyEmbed.create()
            .title("Ticket - " + category.getLabel())
            .description("Welcome " + member.getAsMention() + "!\n\nDescribe your issue and staff will respond shortly.")
            .colorSuccess()
            .fieldInline("Category", category.getEmoji() + " " + category.getLabel())
            .fieldInline("Status", "🟢 Open")
            .thumbnail(member.getEffectiveAvatarUrl())
            .timestampNow()
            .send(channel)
            .setContent(member.getAsMention())
            .setComponents(ActionRow.of(
                actions.primary("📝", "Add Info", e -> showAddInfoModal(e)),
                actions.danger("🔒", "Close Ticket", e -> confirmClose(e, channel))
            ))
            .queue();
    }
    
    private void showAddInfoModal(ButtonInteractionEvent event) {
        clicky.modals()
            .create("add-info", ctx -> {
                String info = ctx.get("info");
                ctx.channel().sendMessage("**Additional info from " + ctx.user().getAsMention() + ":**\n" + info).queue();
                ctx.reply("Info added!");
            })
            .title("Add Information")
            .paragraph("info", "Additional Information", b -> b.required().minLength(10))
            .build()
            .show(event);
    }
    
    private void confirmClose(ButtonInteractionEvent event, TextChannel channel) {
        event.reply("Are you sure you want to close this ticket?")
            .setEphemeral(true)
            .setComponents(clicky.dialogs().confirm("Close", Duration.ofMinutes(2), e -> {
                channel.delete().queue();
            }))
            .queue();
    }
}
```