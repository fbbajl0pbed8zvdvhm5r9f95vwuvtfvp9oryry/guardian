package net.minecraft.network.chat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.function.BiFunction;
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
    public static final Codec<ChatType> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(ChatTypeDecoration.CODEC.fieldOf("chat").forGetter(ChatType::chat), ChatTypeDecoration.CODEC.fieldOf("narration").forGetter(ChatType::narration)).apply(instance, (BiFunction)(ChatType::new));
    });
    public static final ChatTypeDecoration DEFAULT_CHAT_DECORATION = ChatTypeDecoration.withSender("chat.type.text");
    public static final ResourceKey<ChatType> CHAT = create("chat");
    public static final ResourceKey<ChatType> SAY_COMMAND = create("say_command");
    public static final ResourceKey<ChatType> MSG_COMMAND_INCOMING = create("msg_command_incoming");
    public static final ResourceKey<ChatType> MSG_COMMAND_OUTGOING = create("msg_command_outgoing");
    public static final ResourceKey<ChatType> TEAM_MSG_COMMAND_INCOMING = create("team_msg_command_incoming");
    public static final ResourceKey<ChatType> TEAM_MSG_COMMAND_OUTGOING = create("team_msg_command_outgoing");
    public static final ResourceKey<ChatType> EMOTE_COMMAND = create("emote_command");

    public ChatType(ChatTypeDecoration chatTypeDecoration, ChatTypeDecoration chatTypeDecoration2) {
        this.chat = chatTypeDecoration;
        this.narration = chatTypeDecoration2;
    }

    private static ResourceKey<ChatType> create(String string) {
        return ResourceKey.create(Registry.CHAT_TYPE_REGISTRY, new ResourceLocation(string));
    }

    public static Holder<ChatType> bootstrap(Registry<ChatType> registry) {
        BuiltinRegistries.register(registry, (ResourceKey)CHAT, new ChatType(DEFAULT_CHAT_DECORATION, ChatTypeDecoration.withSender("chat.type.text.narrate")));
        BuiltinRegistries.register(registry, (ResourceKey)SAY_COMMAND, new ChatType(ChatTypeDecoration.withSender("chat.type.announcement"), ChatTypeDecoration.withSender("chat.type.text.narrate")));
        BuiltinRegistries.register(registry, (ResourceKey)MSG_COMMAND_INCOMING, new ChatType(ChatTypeDecoration.incomingDirectMessage("commands.message.display.incoming"), ChatTypeDecoration.withSender("chat.type.text.narrate")));
        BuiltinRegistries.register(registry, (ResourceKey)MSG_COMMAND_OUTGOING, new ChatType(ChatTypeDecoration.outgoingDirectMessage("commands.message.display.outgoing"), ChatTypeDecoration.withSender("chat.type.text.narrate")));
        BuiltinRegistries.register(registry, (ResourceKey)TEAM_MSG_COMMAND_INCOMING, new ChatType(ChatTypeDecoration.teamMessage("chat.type.team.text"), ChatTypeDecoration.withSender("chat.type.text.narrate")));
        BuiltinRegistries.register(registry, (ResourceKey)TEAM_MSG_COMMAND_OUTGOING, new ChatType(ChatTypeDecoration.teamMessage("chat.type.team.sent"), ChatTypeDecoration.withSender("chat.type.text.narrate")));
        return BuiltinRegistries.register(registry, (ResourceKey)EMOTE_COMMAND, new ChatType(ChatTypeDecoration.withSender("chat.type.emote"), ChatTypeDecoration.withSender("chat.type.emote")));
    }

    public static Bound bind(ResourceKey<ChatType> resourceKey, Entity entity) {
        return bind(resourceKey, entity.level.registryAccess(), entity.getDisplayName());
    }

    public static Bound bind(ResourceKey<ChatType> resourceKey, CommandSourceStack commandSourceStack) {
        return bind(resourceKey, commandSourceStack.registryAccess(), commandSourceStack.getDisplayName());
    }

    public static Bound bind(ResourceKey<ChatType> resourceKey, RegistryAccess registryAccess, Component component) {
        Registry<ChatType> registry = registryAccess.registryOrThrow(Registry.CHAT_TYPE_REGISTRY);
        return ((ChatType)registry.getOrThrow(resourceKey)).bind(component);
    }

    public Bound bind(Component component) {
        return new Bound(this, component);
    }

    public ChatTypeDecoration chat() {
        return this.chat;
    }

    public ChatTypeDecoration narration() {
        return this.narration;
    }

    public static record Bound(ChatType chatType, Component name, @Nullable Component targetName) {
        Bound(ChatType chatType, Component component) {
            this(chatType, component, (Component)null);
        }

        public Bound(ChatType chatType, Component component, @Nullable Component component2) {
            this.chatType = chatType;
            this.name = component;
            this.targetName = component2;
        }

        public Component decorate(Component component) {
            return this.chatType.chat().decorate(component, this);
        }

        public Component decorateNarration(Component component) {
            return this.chatType.narration().decorate(component, this);
        }

        public Bound withTargetName(Component component) {
            return new Bound(this.chatType, this.name, component);
        }

        public BoundNetwork toNetwork(RegistryAccess registryAccess) {
            Registry<ChatType> registry = registryAccess.registryOrThrow(Registry.CHAT_TYPE_REGISTRY);
            return new BoundNetwork(registry.getId(this.chatType), this.name, this.targetName);
        }

        public ChatType chatType() {
            return this.chatType;
        }

        public Component name() {
            return this.name;
        }

        @Nullable
        public Component targetName() {
            return this.targetName;
        }
    }

    public static record BoundNetwork(int chatType, Component name, @Nullable Component targetName) {
        public BoundNetwork(FriendlyByteBuf friendlyByteBuf) {
            this(friendlyByteBuf.readVarInt(), friendlyByteBuf.readComponent(), (Component)friendlyByteBuf.readNullable(FriendlyByteBuf::readComponent));
        }

        public BoundNetwork(int i, Component component, @Nullable Component component2) {
            this.chatType = i;
            this.name = component;
            this.targetName = component2;
        }

        public void write(FriendlyByteBuf friendlyByteBuf) {
            friendlyByteBuf.writeVarInt(this.chatType);
            friendlyByteBuf.writeComponent(this.name);
            friendlyByteBuf.writeNullable(this.targetName, FriendlyByteBuf::writeComponent);
        }

        public Optional<Bound> resolve(RegistryAccess registryAccess) {
            Registry<ChatType> registry = registryAccess.registryOrThrow(Registry.CHAT_TYPE_REGISTRY);
            ChatType chatType = (ChatType)registry.byId(this.chatType);
            return Optional.ofNullable(chatType).map((chatTypex) -> {
                return new Bound(chatTypex, this.name, this.targetName);
            });
        }

        public int chatType() {
            return this.chatType;
        }

        public Component name() {
            return this.name;
        }

        @Nullable
        public Component targetName() {
            return this.targetName;
        }
    }
}

