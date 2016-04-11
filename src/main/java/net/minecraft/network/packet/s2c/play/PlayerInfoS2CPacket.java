package net.minecraft.network.packet.s2c.play;

import com.google.common.base.Objects;
import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import java.io.IOException;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.world.WorldSettings;

public class PlayerInfoS2CPacket implements Packet<ClientPlayPacketHandler> {
    private PlayerInfoS2CPacket.Action action;
    private final List<PlayerInfoS2CPacket.Entry> entries = Lists.newArrayList();

    public PlayerInfoS2CPacket() {
    }

    public PlayerInfoS2CPacket(PlayerInfoS2CPacket.Action action, ServerPlayerEntity... serverPlayerEntitys) {
        this.action = action;

        for (ServerPlayerEntity serverPlayerEntity : serverPlayerEntitys) {
            this.entries
                .add(
                    new PlayerInfoS2CPacket.Entry(
                        serverPlayerEntity.getGameProfile(),
                        serverPlayerEntity.ping,
                        serverPlayerEntity.interactionManager.getGameMode(),
                        serverPlayerEntity.getPlayerListName()
                    )
                );
        }
    }

    public PlayerInfoS2CPacket(PlayerInfoS2CPacket.Action action, Iterable<ServerPlayerEntity> iterable) {
        this.action = action;

        for (ServerPlayerEntity serverPlayerEntity : iterable) {
            this.entries
                .add(
                    new PlayerInfoS2CPacket.Entry(
                        serverPlayerEntity.getGameProfile(),
                        serverPlayerEntity.ping,
                        serverPlayerEntity.interactionManager.getGameMode(),
                        serverPlayerEntity.getPlayerListName()
                    )
                );
        }
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.action = packetByteBuf.readEnum(PlayerInfoS2CPacket.Action.class);
        int i = packetByteBuf.readVarInt();

        for (int j = 0; j < i; j++) {
            GameProfile gameProfile = null;
            int k = 0;
            WorldSettings.GameMode gameMode = null;
            Text text = null;
            switch (this.action) {
                case ADD_PLAYER:
                    gameProfile = new GameProfile(packetByteBuf.readUuid(), packetByteBuf.readString(16));
                    int l = packetByteBuf.readVarInt();
                    int m = 0;

                    for (; m < l; m++) {
                        String string = packetByteBuf.readString(32767);
                        String string2 = packetByteBuf.readString(32767);
                        if (packetByteBuf.readBoolean()) {
                            gameProfile.getProperties().put(string, new Property(string, string2, packetByteBuf.readString(32767)));
                        } else {
                            gameProfile.getProperties().put(string, new Property(string, string2));
                        }
                    }

                    gameMode = WorldSettings.GameMode.byId(packetByteBuf.readVarInt());
                    k = packetByteBuf.readVarInt();
                    if (packetByteBuf.readBoolean()) {
                        text = packetByteBuf.readText();
                    }
                    break;
                case UPDATE_GAME_MODE:
                    gameProfile = new GameProfile(packetByteBuf.readUuid(), null);
                    gameMode = WorldSettings.GameMode.byId(packetByteBuf.readVarInt());
                    break;
                case UPDATE_PING:
                    gameProfile = new GameProfile(packetByteBuf.readUuid(), null);
                    k = packetByteBuf.readVarInt();
                    break;
                case UPDATE_DISPLAY_NAME:
                    gameProfile = new GameProfile(packetByteBuf.readUuid(), null);
                    if (packetByteBuf.readBoolean()) {
                        text = packetByteBuf.readText();
                    }
                    break;
                case REMOVE_PLAYER:
                    gameProfile = new GameProfile(packetByteBuf.readUuid(), null);
            }

            this.entries.add(new PlayerInfoS2CPacket.Entry(gameProfile, k, gameMode, text));
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeEnum(this.action);
        packetByteBuf.writeVarInt(this.entries.size());

        for (PlayerInfoS2CPacket.Entry entry : this.entries) {
            switch (this.action) {
                case ADD_PLAYER:
                    packetByteBuf.writeUuid(entry.getProfile().getId());
                    packetByteBuf.writeString(entry.getProfile().getName());
                    packetByteBuf.writeVarInt(entry.getProfile().getProperties().size());

                    for (Property property : entry.getProfile().getProperties().values()) {
                        packetByteBuf.writeString(property.getName());
                        packetByteBuf.writeString(property.getValue());
                        if (property.hasSignature()) {
                            packetByteBuf.writeBoolean(true);
                            packetByteBuf.writeString(property.getSignature());
                        } else {
                            packetByteBuf.writeBoolean(false);
                        }
                    }

                    packetByteBuf.writeVarInt(entry.getGameMode().getId());
                    packetByteBuf.writeVarInt(entry.getPing());
                    if (entry.getDisplayName() == null) {
                        packetByteBuf.writeBoolean(false);
                    } else {
                        packetByteBuf.writeBoolean(true);
                        packetByteBuf.writeText(entry.getDisplayName());
                    }
                    break;
                case UPDATE_GAME_MODE:
                    packetByteBuf.writeUuid(entry.getProfile().getId());
                    packetByteBuf.writeVarInt(entry.getGameMode().getId());
                    break;
                case UPDATE_PING:
                    packetByteBuf.writeUuid(entry.getProfile().getId());
                    packetByteBuf.writeVarInt(entry.getPing());
                    break;
                case UPDATE_DISPLAY_NAME:
                    packetByteBuf.writeUuid(entry.getProfile().getId());
                    if (entry.getDisplayName() == null) {
                        packetByteBuf.writeBoolean(false);
                    } else {
                        packetByteBuf.writeBoolean(true);
                        packetByteBuf.writeText(entry.getDisplayName());
                    }
                    break;
                case REMOVE_PLAYER:
                    packetByteBuf.writeUuid(entry.getProfile().getId());
            }
        }
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handlePlayerInfo(this);
    }

    @Environment(EnvType.CLIENT)
    public List<PlayerInfoS2CPacket.Entry> getEntries() {
        return this.entries;
    }

    @Environment(EnvType.CLIENT)
    public PlayerInfoS2CPacket.Action getAction() {
        return this.action;
    }

    @Override
    public String toString() {
        return Objects.toStringHelper(this).add("action", this.action).add("entries", this.entries).toString();
    }

    public enum Action {
        ADD_PLAYER,
        UPDATE_GAME_MODE,
        UPDATE_PING,
        UPDATE_DISPLAY_NAME,
        REMOVE_PLAYER;
    }

    public class Entry {
        private final int ping;
        private final WorldSettings.GameMode gameMode;
        private final GameProfile profile;
        private final Text displayName;

        public Entry(GameProfile gameProfile, int i, WorldSettings.GameMode gameMode, @Nullable Text text) {
            this.profile = gameProfile;
            this.ping = i;
            this.gameMode = gameMode;
            this.displayName = text;
        }

        public GameProfile getProfile() {
            return this.profile;
        }

        public int getPing() {
            return this.ping;
        }

        public WorldSettings.GameMode getGameMode() {
            return this.gameMode;
        }

        @Nullable
        public Text getDisplayName() {
            return this.displayName;
        }

        @Override
        public String toString() {
            return Objects.toStringHelper(this)
                .add("latency", this.ping)
                .add("gameMode", this.gameMode)
                .add("profile", this.profile)
                .add("displayName", this.displayName == null ? null : Text.Serializer.toJson(this.displayName))
                .toString();
        }
    }
}

