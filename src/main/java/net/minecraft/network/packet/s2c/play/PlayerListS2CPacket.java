package net.minecraft.network.packet.s2c.play;

import com.google.common.base.MoreObjects;
import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import java.util.Collection;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2703$class_5893;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.world.GameMode;

public class PlayerListS2CPacket implements Packet<ClientPlayPacketListener> {
    private final class_2703$class_5893 action;
    private final List<PlayerListS2CPacket.Entry> entries;

    public PlayerListS2CPacket(class_2703$class_5893 action, ServerPlayerEntity... players) {
        this.action = action;
        this.entries = Lists.newArrayListWithCapacity(players.length);

        for (ServerPlayerEntity serverPlayerEntity : players) {
            this.entries
                .add(
                    new PlayerListS2CPacket.Entry(
                        serverPlayerEntity.getGameProfile(),
                        serverPlayerEntity.pingMilliseconds,
                        serverPlayerEntity.interactionManager.getGameMode(),
                        serverPlayerEntity.getPlayerListName()
                    )
                );
        }
    }

    public PlayerListS2CPacket(class_2703$class_5893 enum_, Collection<ServerPlayerEntity> collection) {
        this.action = enum_;
        this.entries = Lists.newArrayListWithCapacity(collection.size());

        for (ServerPlayerEntity serverPlayerEntity : collection) {
            this.entries
                .add(
                    new PlayerListS2CPacket.Entry(
                        serverPlayerEntity.getGameProfile(),
                        serverPlayerEntity.pingMilliseconds,
                        serverPlayerEntity.interactionManager.getGameMode(),
                        serverPlayerEntity.getPlayerListName()
                    )
                );
        }
    }

    public PlayerListS2CPacket(PacketByteBuf packetByteBuf) {
        this.action = packetByteBuf.readEnumConstant(class_2703$class_5893.class);
        this.entries = packetByteBuf.method_34066(this.action::method_34150);
    }

    @Override
    public void write(PacketByteBuf buf) {
        buf.writeEnumConstant(this.action);
        buf.method_34062(this.entries, this.action::method_34151);
    }

    public void apply(ClientPlayPacketListener clientPlayPacketListener) {
        clientPlayPacketListener.onPlayerList(this);
    }

    @Environment(EnvType.CLIENT)
    public List<PlayerListS2CPacket.Entry> getEntries() {
        return this.entries;
    }

    @Environment(EnvType.CLIENT)
    public class_2703$class_5893 getAction() {
        return this.action;
    }

    @Nullable
    private static Text method_34149(PacketByteBuf packetByteBuf) {
        return packetByteBuf.readBoolean() ? packetByteBuf.readText() : null;
    }

    private static void method_34148(PacketByteBuf packetByteBuf, @Nullable Text text) {
        if (text == null) {
            packetByteBuf.writeBoolean(false);
        } else {
            packetByteBuf.writeBoolean(true);
            packetByteBuf.writeText(text);
        }
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this).add("action", this.action).add("entries", this.entries).toString();
    }

    public static class Entry {
        private final int latency;
        private final GameMode gameMode;
        private final GameProfile profile;
        @Nullable
        private final Text displayName;

        public Entry(GameProfile gameProfile, int i, @Nullable GameMode gameMode, @Nullable Text text) {
            this.profile = gameProfile;
            this.latency = i;
            this.gameMode = gameMode;
            this.displayName = text;
        }

        public GameProfile getProfile() {
            return this.profile;
        }

        public int getLatency() {
            return this.latency;
        }

        public GameMode getGameMode() {
            return this.gameMode;
        }

        @Nullable
        public Text getDisplayName() {
            return this.displayName;
        }

        @Override
        public String toString() {
            return MoreObjects.toStringHelper(this)
                .add("latency", this.latency)
                .add("gameMode", this.gameMode)
                .add("profile", this.profile)
                .add("displayName", this.displayName == null ? null : Text.Serializer.toJson(this.displayName))
                .toString();
        }
    }
}

