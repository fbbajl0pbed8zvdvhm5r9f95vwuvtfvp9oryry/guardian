package net.minecraft.network.chat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.data.BuiltinRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public record ChatType(ChatTypeDecoration chat, ChatTypeDecoration narration) {
    public static final Codec<ChatType> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                ChatTypeDecoration.CODEC.fieldOf("chat").forGetter(ChatType::chat),
                ChatTypeDecoration.CODEC.fieldOf("narration").forGetter(ChatType::narration)
            )
            .apply(instance, ChatType::new)
    );
    public static final ChatTypeDecoration DEFAULT_CHAT_DECORATION = ChatTypeDecoration.withSender("chat.type.text");
    public static final ResourceKey<ChatType> CHAT = create("chat");
    public static final ResourceKey<ChatType> SAY_COMMAND = create("say_command");
    public static final ResourceKey<ChatType> MSG_COMMAND_INCOMING = create("msg_command_incoming");
    public static final ResourceKey<ChatType> MSG_COMMAND_OUTGOING = create("msg_command_outgoing");
    public static final ResourceKey<ChatType> TEAM_MSG_COMMAND_INCOMING = create("team_msg_command_incoming");
    public static final ResourceKey<ChatType> TEAM_MSG_COMMAND_OUTGOING = create("team_msg_command_outgoing");
    public static final ResourceKey<ChatType> EMOTE_COMMAND = create("emote_command");

    private static ResourceKey<ChatType> create(String key) {
        return ResourceKey.create(Registry.CHAT_TYPE_REGISTRY, new ResourceLocation(key));
    }

    public static Holder<ChatType> bootstrap(Registry<ChatType> registry) {
        BuiltinRegistries.register(registry, CHAT, new ChatType(DEFAULT_CHAT_DECORATION, ChatTypeDecoration.withSender("chat.type.text.narrate")));
        BuiltinRegistries.register(
            registry,
            SAY_COMMAND,
            new ChatType(ChatTypeDecoration.withSender("chat.type.announcement"), ChatTypeDecoration.withSender("chat.type.text.narrate"))
        );
        BuiltinRegistries.register(
            registry,
            MSG_COMMAND_INCOMING,
            new ChatType(ChatTypeDecoration.incomingDirectMessage("commands.message.display.incoming"), ChatTypeDecoration.withSender("chat.type.text.narrate"))
        );
        BuiltinRegistries.register(
            registry,
            MSG_COMMAND_OUTGOING,
            new ChatType(ChatTypeDecoration.outgoingDirectMessage("commands.message.display.outgoing"), ChatTypeDecoration.withSender("chat.type.text.narrate"))
        );
        BuiltinRegistries.register(
            registry,
            TEAM_MSG_COMMAND_INCOMING,
            new ChatType(ChatTypeDecoration.teamMessage("chat.type.team.text"), ChatTypeDecoration.withSender("chat.type.text.narrate"))
        );
        BuiltinRegistries.register(
            registry,
            TEAM_MSG_COMMAND_OUTGOING,
            new ChatType(ChatTypeDecoration.teamMessage("chat.type.team.sent"), ChatTypeDecoration.withSender("chat.type.text.narrate"))
        );
        return BuiltinRegistries.register(
            registry, EMOTE_COMMAND, new ChatType(ChatTypeDecoration.withSender("chat.type.emote"), ChatTypeDecoration.withSender("chat.type.emote"))
        );
    }

    public static ChatType.Bound bind(ResourceKey<ChatType> chatTypeKey, Entity entity) {
        return bind(chatTypeKey, entity.level.registryAccess(), entity.getDisplayName());
    }

    public static ChatType.Bound bind(ResourceKey<ChatType> chatTypeKey, CommandSourceStack source) {
        return bind(chatTypeKey, source.registryAccess(), source.getDisplayName());
    }

    public static ChatType.Bound bind(ResourceKey<ChatType> chatTypeKey, RegistryAccess registryAccess, Component name) {
        Registry<ChatType> registry = registryAccess.registryOrThrow(Registry.CHAT_TYPE_REGISTRY);
        return registry.getOrThrow(chatTypeKey).bind(name);
    }

    public ChatType.Bound bind(Component name) {
        return new ChatType.Bound(this, name);
    }

    public record Bound(ChatType chatType, Component name, @Nullable Component targetName) {
        Bound(ChatType chatType, Component name) {
            this(chatType, name, null);
        }

        public Component decorate(Component content) {
            return this.chatType.chat().decorate(content, this);
        }

        public Component decorateNarration(Component content) {
            return this.chatType.narration().decorate(content, this);
        }

        public ChatType.Bound withTargetName(Component targetName) {
            return new ChatType.Bound(this.chatType, this.name, targetName);
        }

        public ChatType.BoundNetwork toNetwork(RegistryAccess registryAccess) {
            Registry<ChatType> registry = registryAccess.registryOrThrow(Registry.CHAT_TYPE_REGISTRY);
            return new ChatType.BoundNetwork(registry.getId(this.chatType), this.name, this.targetName);
        }
    }

    public record BoundNetwork(int chatType, Component name, @Nullable Component targetName) {
        public BoundNetwork(FriendlyByteBuf buffer) {
            this(buffer.readVarInt(), buffer.readComponent(), buffer.readNullable(FriendlyByteBuf::readComponent));
        }

        public void write(FriendlyByteBuf buffer) {
            buffer.writeVarInt(this.chatType);
            buffer.writeComponent(this.name);
            buffer.writeNullable(this.targetName, FriendlyByteBuf::writeComponent);
        }

        public Optional<ChatType.Bound> resolve(RegistryAccess registryAccess) {
            Registry<ChatType> registry = registryAccess.registryOrThrow(Registry.CHAT_TYPE_REGISTRY);
            ChatType chatType = registry.byId(this.chatType);
            return Optional.ofNullable(chatType).map(chatTypex -> new ChatType.Bound(chatTypex, this.name, this.targetName));
        }
    }
}

