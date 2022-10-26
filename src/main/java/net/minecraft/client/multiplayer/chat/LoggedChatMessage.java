package net.minecraft.client.multiplayer.chat;

import com.mojang.authlib.GameProfile;
import com.mojang.datafixers.util.Function4;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.UUID;
import java.util.function.BiFunction;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.util.ExtraCodecs;

@Environment(EnvType.CLIENT)
public interface LoggedChatMessage extends LoggedChatEvent {
    static Player player(GameProfile gameProfile, Component component, PlayerChatMessage playerChatMessage, ChatTrustLevel chatTrustLevel) {
        return new Player(gameProfile, component, playerChatMessage, chatTrustLevel);
    }

    static System system(Component component, Instant instant) {
        return new System(component, instant);
    }

    Component toContentComponent();

    default Component toNarrationComponent() {
        return this.toContentComponent();
    }

    boolean canReport(UUID var1);

    @Environment(EnvType.CLIENT)
    public static record Player(GameProfile profile, Component displayName, PlayerChatMessage message, ChatTrustLevel trustLevel) implements LoggedChatMessage {
        public static final Codec<Player> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(ExtraCodecs.GAME_PROFILE.fieldOf("profile").forGetter(Player::profile), ExtraCodecs.COMPONENT.fieldOf("display_name").forGetter(Player::displayName), PlayerChatMessage.MAP_CODEC.forGetter(Player::message), ChatTrustLevel.CODEC.optionalFieldOf("trust_level", ChatTrustLevel.SECURE).forGetter(Player::trustLevel)).apply(instance, (Function4)(Player::new));
        });
        private static final DateTimeFormatter TIME_FORMATTER;

        public Player(GameProfile gameProfile, Component component, PlayerChatMessage playerChatMessage, ChatTrustLevel chatTrustLevel) {
            this.profile = gameProfile;
            this.displayName = component;
            this.message = playerChatMessage;
            this.trustLevel = chatTrustLevel;
        }

        public Component toContentComponent() {
            if (!this.message.filterMask().isEmpty()) {
                Component component = this.message.filterMask().applyWithFormatting(this.message.signedContent());
                return (Component)(component != null ? component : Component.empty());
            } else {
                return this.message.decoratedContent();
            }
        }

        public Component toNarrationComponent() {
            Component component = this.toContentComponent();
            Component component2 = this.getTimeComponent();
            return Component.translatable("gui.chatSelection.message.narrate", this.displayName, component, component2);
        }

        public Component toHeadingComponent() {
            Component component = this.getTimeComponent();
            return Component.translatable("gui.chatSelection.heading", this.displayName, component);
        }

        private Component getTimeComponent() {
            LocalDateTime localDateTime = LocalDateTime.ofInstant(this.message.timeStamp(), ZoneOffset.systemDefault());
            return Component.literal(localDateTime.format(TIME_FORMATTER)).withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY);
        }

        public boolean canReport(UUID uUID) {
            return this.message.hasSignatureFrom(uUID);
        }

        public UUID profileId() {
            return this.profile.getId();
        }

        public LoggedChatEvent.Type type() {
            return LoggedChatEvent.Type.PLAYER;
        }

        public GameProfile profile() {
            return this.profile;
        }

        public Component displayName() {
            return this.displayName;
        }

        public PlayerChatMessage message() {
            return this.message;
        }

        public ChatTrustLevel trustLevel() {
            return this.trustLevel;
        }

        static {
            TIME_FORMATTER = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT);
        }
    }

    @Environment(EnvType.CLIENT)
    public static record System(Component message, Instant timeStamp) implements LoggedChatMessage {
        public static final Codec<System> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(ExtraCodecs.COMPONENT.fieldOf("message").forGetter(System::message), ExtraCodecs.INSTANT_ISO8601.fieldOf("time_stamp").forGetter(System::timeStamp)).apply(instance, (BiFunction)(System::new));
        });

        public System(Component component, Instant instant) {
            this.message = component;
            this.timeStamp = instant;
        }

        public Component toContentComponent() {
            return this.message;
        }

        public boolean canReport(UUID uUID) {
            return false;
        }

        public LoggedChatEvent.Type type() {
            return LoggedChatEvent.Type.SYSTEM;
        }

        public Component message() {
            return this.message;
        }

        public Instant timeStamp() {
            return this.timeStamp;
        }
    }
}

