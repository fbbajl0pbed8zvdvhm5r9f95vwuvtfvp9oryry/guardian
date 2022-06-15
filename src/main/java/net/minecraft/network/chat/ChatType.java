package net.minecraft.network.chat;

import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.data.BuiltinRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;

public record ChatType(Optional<TextDisplay> chat, Optional<TextDisplay> overlay, Optional<Narration> narration) {
    public static final Codec<ChatType> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(ChatType.TextDisplay.CODEC.optionalFieldOf("chat").forGetter(ChatType::chat), ChatType.TextDisplay.CODEC.optionalFieldOf("overlay").forGetter(ChatType::overlay), ChatType.Narration.CODEC.optionalFieldOf("narration").forGetter(ChatType::narration)).apply(instance, (Function3)(ChatType::new));
    });
    public static final ChatTypeDecoration DEFAULT_CHAT_DECORATION = ChatTypeDecoration.withSender("chat.type.text");
    public static final ResourceKey<ChatType> CHAT = create("chat");
    public static final ResourceKey<ChatType> SYSTEM = create("system");
    public static final ResourceKey<ChatType> GAME_INFO = create("game_info");
    public static final ResourceKey<ChatType> SAY_COMMAND = create("say_command");
    public static final ResourceKey<ChatType> MSG_COMMAND = create("msg_command");
    public static final ResourceKey<ChatType> TEAM_MSG_COMMAND = create("team_msg_command");
    public static final ResourceKey<ChatType> EMOTE_COMMAND = create("emote_command");
    public static final ResourceKey<ChatType> TELLRAW_COMMAND = create("tellraw_command");

    public ChatType(Optional<TextDisplay> optional, Optional<TextDisplay> optional2, Optional<Narration> optional3) {
        this.chat = optional;
        this.overlay = optional2;
        this.narration = optional3;
    }

    private static ResourceKey<ChatType> create(String string) {
        return ResourceKey.create(Registry.CHAT_TYPE_REGISTRY, new ResourceLocation(string));
    }

    public static Holder<ChatType> bootstrap(Registry<ChatType> registry) {
        BuiltinRegistries.register(registry, (ResourceKey)CHAT, new ChatType(Optional.of(ChatType.TextDisplay.decorated(DEFAULT_CHAT_DECORATION)), Optional.empty(), Optional.of(ChatType.Narration.decorated(ChatTypeDecoration.withSender("chat.type.text.narrate"), ChatType.Narration.Priority.CHAT))));
        BuiltinRegistries.register(registry, (ResourceKey)SYSTEM, new ChatType(Optional.of(ChatType.TextDisplay.undecorated()), Optional.empty(), Optional.of(ChatType.Narration.undecorated(ChatType.Narration.Priority.SYSTEM))));
        BuiltinRegistries.register(registry, (ResourceKey)GAME_INFO, new ChatType(Optional.empty(), Optional.of(ChatType.TextDisplay.undecorated()), Optional.of(ChatType.Narration.undecorated(ChatType.Narration.Priority.SYSTEM))));
        BuiltinRegistries.register(registry, (ResourceKey)SAY_COMMAND, new ChatType(Optional.of(ChatType.TextDisplay.decorated(ChatTypeDecoration.withSender("chat.type.announcement"))), Optional.empty(), Optional.of(ChatType.Narration.decorated(ChatTypeDecoration.withSender("chat.type.text.narrate"), ChatType.Narration.Priority.CHAT))));
        BuiltinRegistries.register(registry, (ResourceKey)MSG_COMMAND, new ChatType(Optional.of(ChatType.TextDisplay.decorated(ChatTypeDecoration.directMessage("commands.message.display.incoming"))), Optional.empty(), Optional.of(ChatType.Narration.decorated(ChatTypeDecoration.withSender("chat.type.text.narrate"), ChatType.Narration.Priority.CHAT))));
        BuiltinRegistries.register(registry, (ResourceKey)TEAM_MSG_COMMAND, new ChatType(Optional.of(ChatType.TextDisplay.decorated(ChatTypeDecoration.teamMessage("chat.type.team.text"))), Optional.empty(), Optional.of(ChatType.Narration.decorated(ChatTypeDecoration.withSender("chat.type.text.narrate"), ChatType.Narration.Priority.CHAT))));
        BuiltinRegistries.register(registry, (ResourceKey)EMOTE_COMMAND, new ChatType(Optional.of(ChatType.TextDisplay.decorated(ChatTypeDecoration.withSender("chat.type.emote"))), Optional.empty(), Optional.of(ChatType.Narration.decorated(ChatTypeDecoration.withSender("chat.type.emote"), ChatType.Narration.Priority.CHAT))));
        return BuiltinRegistries.register(registry, (ResourceKey)TELLRAW_COMMAND, new ChatType(Optional.of(ChatType.TextDisplay.undecorated()), Optional.empty(), Optional.of(ChatType.Narration.undecorated(ChatType.Narration.Priority.CHAT))));
    }

    public Optional<TextDisplay> chat() {
        return this.chat;
    }

    public Optional<TextDisplay> overlay() {
        return this.overlay;
    }

    public Optional<Narration> narration() {
        return this.narration;
    }

    public static record TextDisplay(Optional<ChatTypeDecoration> decoration) {
        public static final Codec<TextDisplay> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(ChatTypeDecoration.CODEC.optionalFieldOf("decoration").forGetter(TextDisplay::decoration)).apply(instance, (Function)(TextDisplay::new));
        });

        public TextDisplay(Optional<ChatTypeDecoration> optional) {
            this.decoration = optional;
        }

        public static TextDisplay undecorated() {
            return new TextDisplay(Optional.empty());
        }

        public static TextDisplay decorated(ChatTypeDecoration chatTypeDecoration) {
            return new TextDisplay(Optional.of(chatTypeDecoration));
        }

        public Component decorate(Component component, @Nullable ChatSender chatSender) {
            return (Component)this.decoration.map((chatTypeDecoration) -> {
                return chatTypeDecoration.decorate(component, chatSender);
            }).orElse(component);
        }

        public Optional<ChatTypeDecoration> decoration() {
            return this.decoration;
        }
    }

    public static record Narration(Optional<ChatTypeDecoration> decoration, Priority priority) {
        public static final Codec<Narration> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(ChatTypeDecoration.CODEC.optionalFieldOf("decoration").forGetter(Narration::decoration), ChatType.Narration.Priority.CODEC.fieldOf("priority").forGetter(Narration::priority)).apply(instance, (BiFunction)(Narration::new));
        });

        public Narration(Optional<ChatTypeDecoration> optional, Priority priority) {
            this.decoration = optional;
            this.priority = priority;
        }

        public static Narration undecorated(Priority priority) {
            return new Narration(Optional.empty(), priority);
        }

        public static Narration decorated(ChatTypeDecoration chatTypeDecoration, Priority priority) {
            return new Narration(Optional.of(chatTypeDecoration), priority);
        }

        public Component decorate(Component component, @Nullable ChatSender chatSender) {
            return (Component)this.decoration.map((chatTypeDecoration) -> {
                return chatTypeDecoration.decorate(component, chatSender);
            }).orElse(component);
        }

        public Optional<ChatTypeDecoration> decoration() {
            return this.decoration;
        }

        public Priority priority() {
            return this.priority;
        }

        public static enum Priority implements StringRepresentable {
            CHAT("chat", false),
            SYSTEM("system", true);

            public static final Codec<Priority> CODEC = StringRepresentable.fromEnum(Priority::values);
            private final String name;
            private final boolean interrupts;

            private Priority(String string, boolean bl) {
                this.name = string;
                this.interrupts = bl;
            }

            public boolean interrupts() {
                return this.interrupts;
            }

            public String getSerializedName() {
                return this.name;
            }
        }
    }
}

