package net.minecraft.client.multiplayer.chat;

import com.mojang.serialization.Codec;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.StringRepresentable;

@Environment(EnvType.CLIENT)
public interface LoggedChatEvent {
    Codec<LoggedChatEvent> CODEC = StringRepresentable.fromEnum(Type::values).dispatch(LoggedChatEvent::type, Type::codec);

    Type type();

    @Environment(EnvType.CLIENT)
    public static enum Type implements StringRepresentable {
        PLAYER("player", () -> {
            return LoggedChatMessage.Player.CODEC;
        }),
        SYSTEM("system", () -> {
            return LoggedChatMessage.System.CODEC;
        });

        private final String serializedName;
        private final Supplier<Codec<? extends LoggedChatEvent>> codec;

        private Type(String string, Supplier supplier) {
            this.serializedName = string;
            this.codec = supplier;
        }

        private Codec<? extends LoggedChatEvent> codec() {
            return (Codec)this.codec.get();
        }

        public String getSerializedName() {
            return this.serializedName;
        }
    }
}

