package net.minecraft.network.protocol.game;

import com.google.common.base.MoreObjects;
import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import java.util.Collection;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.ProfilePublicKey;
import net.minecraft.world.level.GameType;

public class ClientboundPlayerInfoPacket implements Packet<ClientGamePacketListener> {
    private final ClientboundPlayerInfoPacket.Action action;
    private final List<ClientboundPlayerInfoPacket.PlayerUpdate> entries;

    public ClientboundPlayerInfoPacket(ClientboundPlayerInfoPacket.Action action, ServerPlayer... players) {
        this.action = action;
        this.entries = Lists.newArrayListWithCapacity(players.length);

        for (ServerPlayer serverPlayer : players) {
            this.entries.add(createPlayerUpdate(serverPlayer));
        }
    }

    public ClientboundPlayerInfoPacket(ClientboundPlayerInfoPacket.Action action, Collection<ServerPlayer> players) {
        this.action = action;
        this.entries = Lists.newArrayListWithCapacity(players.size());

        for (ServerPlayer serverPlayer : players) {
            this.entries.add(createPlayerUpdate(serverPlayer));
        }
    }

    public ClientboundPlayerInfoPacket(FriendlyByteBuf buffer) {
        this.action = buffer.readEnum(ClientboundPlayerInfoPacket.Action.class);
        this.entries = buffer.readList(this.action::read);
    }

    private static ClientboundPlayerInfoPacket.PlayerUpdate createPlayerUpdate(ServerPlayer player) {
        ProfilePublicKey profilePublicKey = player.getProfilePublicKey();
        ProfilePublicKey.Data data = profilePublicKey != null ? profilePublicKey.data() : null;
        return new ClientboundPlayerInfoPacket.PlayerUpdate(
            player.getGameProfile(), player.latency, player.gameMode.getGameModeForPlayer(), player.getTabListDisplayName(), data
        );
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeEnum(this.action);
        buffer.writeCollection(this.entries, this.action::write);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handlePlayerInfo(this);
    }

    public List<ClientboundPlayerInfoPacket.PlayerUpdate> getEntries() {
        return this.entries;
    }

    public ClientboundPlayerInfoPacket.Action getAction() {
        return this.action;
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this).add("action", this.action).add("entries", this.entries).toString();
    }

    public enum Action {
        ADD_PLAYER {
            @Override
            protected ClientboundPlayerInfoPacket.PlayerUpdate read(FriendlyByteBuf buffer) {
                GameProfile gameProfile = buffer.readGameProfile();
                GameType gameType = GameType.byId(buffer.readVarInt());
                int i = buffer.readVarInt();
                Component component = buffer.readNullable(FriendlyByteBuf::readComponent);
                ProfilePublicKey.Data data = buffer.readNullable(ProfilePublicKey.Data::new);
                return new ClientboundPlayerInfoPacket.PlayerUpdate(gameProfile, i, gameType, component, data);
            }

            @Override
            protected void write(FriendlyByteBuf buffer, ClientboundPlayerInfoPacket.PlayerUpdate updateData) {
                buffer.writeGameProfile(updateData.getProfile());
                buffer.writeVarInt(updateData.getGameMode().getId());
                buffer.writeVarInt(updateData.getLatency());
                buffer.writeNullable(updateData.getDisplayName(), FriendlyByteBuf::writeComponent);
                buffer.writeNullable(updateData.getProfilePublicKey(), (friendlyByteBuf, data) -> data.write(friendlyByteBuf));
            }
        },
        UPDATE_GAME_MODE {
            @Override
            protected ClientboundPlayerInfoPacket.PlayerUpdate read(FriendlyByteBuf buffer) {
                GameProfile gameProfile = new GameProfile(buffer.readUUID(), null);
                GameType gameType = GameType.byId(buffer.readVarInt());
                return new ClientboundPlayerInfoPacket.PlayerUpdate(gameProfile, 0, gameType, null, null);
            }

            @Override
            protected void write(FriendlyByteBuf buffer, ClientboundPlayerInfoPacket.PlayerUpdate updateData) {
                buffer.writeUUID(updateData.getProfile().getId());
                buffer.writeVarInt(updateData.getGameMode().getId());
            }
        },
        UPDATE_LATENCY {
            @Override
            protected ClientboundPlayerInfoPacket.PlayerUpdate read(FriendlyByteBuf buffer) {
                GameProfile gameProfile = new GameProfile(buffer.readUUID(), null);
                int i = buffer.readVarInt();
                return new ClientboundPlayerInfoPacket.PlayerUpdate(gameProfile, i, null, null, null);
            }

            @Override
            protected void write(FriendlyByteBuf buffer, ClientboundPlayerInfoPacket.PlayerUpdate updateData) {
                buffer.writeUUID(updateData.getProfile().getId());
                buffer.writeVarInt(updateData.getLatency());
            }
        },
        UPDATE_DISPLAY_NAME {
            @Override
            protected ClientboundPlayerInfoPacket.PlayerUpdate read(FriendlyByteBuf buffer) {
                GameProfile gameProfile = new GameProfile(buffer.readUUID(), null);
                Component component = buffer.readNullable(FriendlyByteBuf::readComponent);
                return new ClientboundPlayerInfoPacket.PlayerUpdate(gameProfile, 0, null, component, null);
            }

            @Override
            protected void write(FriendlyByteBuf buffer, ClientboundPlayerInfoPacket.PlayerUpdate updateData) {
                buffer.writeUUID(updateData.getProfile().getId());
                buffer.writeNullable(updateData.getDisplayName(), FriendlyByteBuf::writeComponent);
            }
        },
        REMOVE_PLAYER {
            @Override
            protected ClientboundPlayerInfoPacket.PlayerUpdate read(FriendlyByteBuf buffer) {
                GameProfile gameProfile = new GameProfile(buffer.readUUID(), null);
                return new ClientboundPlayerInfoPacket.PlayerUpdate(gameProfile, 0, null, null, null);
            }

            @Override
            protected void write(FriendlyByteBuf buffer, ClientboundPlayerInfoPacket.PlayerUpdate updateData) {
                buffer.writeUUID(updateData.getProfile().getId());
            }
        };

        protected abstract ClientboundPlayerInfoPacket.PlayerUpdate read(FriendlyByteBuf buffer);

        protected abstract void write(FriendlyByteBuf buffer, ClientboundPlayerInfoPacket.PlayerUpdate updateData);
    }

    public static class PlayerUpdate {
        private final int latency;
        private final GameType gameMode;
        private final GameProfile profile;
        @Nullable
        private final Component displayName;
        @Nullable
        private final ProfilePublicKey.Data profilePublicKey;

        public PlayerUpdate(
            GameProfile profile, int latency, @Nullable GameType gameMode, @Nullable Component displayName, @Nullable ProfilePublicKey.Data profilePublicKey
        ) {
            this.profile = profile;
            this.latency = latency;
            this.gameMode = gameMode;
            this.displayName = displayName;
            this.profilePublicKey = profilePublicKey;
        }

        public GameProfile getProfile() {
            return this.profile;
        }

        public int getLatency() {
            return this.latency;
        }

        public GameType getGameMode() {
            return this.gameMode;
        }

        @Nullable
        public Component getDisplayName() {
            return this.displayName;
        }

        @Nullable
        public ProfilePublicKey.Data getProfilePublicKey() {
            return this.profilePublicKey;
        }

        @Override
        public String toString() {
            return MoreObjects.toStringHelper(this)
                .add("latency", this.latency)
                .add("gameMode", this.gameMode)
                .add("profile", this.profile)
                .add("displayName", this.displayName == null ? null : Component.Serializer.toJson(this.displayName))
                .add("profilePublicKey", this.profilePublicKey)
                .toString();
        }
    }
}

