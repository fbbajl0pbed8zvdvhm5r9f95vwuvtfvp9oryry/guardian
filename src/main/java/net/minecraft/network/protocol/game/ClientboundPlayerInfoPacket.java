package net.minecraft.network.protocol.game;

import com.google.common.base.MoreObjects;
import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import java.util.Collection;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;

public class ClientboundPlayerInfoPacket implements Packet<ClientGamePacketListener> {
    private final ClientboundPlayerInfoPacket.Action action;
    private final List<ClientboundPlayerInfoPacket.PlayerUpdate> entries;

    public ClientboundPlayerInfoPacket(ClientboundPlayerInfoPacket.Action action, ServerPlayer... players) {
        this.action = action;
        this.entries = Lists.newArrayListWithCapacity(players.length);

        for (ServerPlayer serverPlayer : players) {
            this.entries
                .add(
                    new ClientboundPlayerInfoPacket.PlayerUpdate(
                        serverPlayer.getGameProfile(), serverPlayer.latency, serverPlayer.gameMode.getGameModeForPlayer(), serverPlayer.getTabListDisplayName()
                    )
                );
        }
    }

    public ClientboundPlayerInfoPacket(ClientboundPlayerInfoPacket.Action action, Collection<ServerPlayer> players) {
        this.action = action;
        this.entries = Lists.newArrayListWithCapacity(players.size());

        for (ServerPlayer serverPlayer : players) {
            this.entries
                .add(
                    new ClientboundPlayerInfoPacket.PlayerUpdate(
                        serverPlayer.getGameProfile(), serverPlayer.latency, serverPlayer.gameMode.getGameModeForPlayer(), serverPlayer.getTabListDisplayName()
                    )
                );
        }
    }

    public ClientboundPlayerInfoPacket(FriendlyByteBuf buffer) {
        this.action = buffer.readEnum(ClientboundPlayerInfoPacket.Action.class);
        this.entries = buffer.readList(this.action::read);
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

    @Nullable
    static Component readDisplayName(FriendlyByteBuf buffer) {
        return buffer.readBoolean() ? buffer.readComponent() : null;
    }

    static void writeDisplayName(FriendlyByteBuf buffer, @Nullable Component displayName) {
        if (displayName == null) {
            buffer.writeBoolean(false);
        } else {
            buffer.writeBoolean(true);
            buffer.writeComponent(displayName);
        }
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this).add("action", this.action).add("entries", this.entries).toString();
    }

    public enum Action {
        ADD_PLAYER {
            @Override
            protected ClientboundPlayerInfoPacket.PlayerUpdate read(FriendlyByteBuf buffer) {
                GameProfile gameProfile = new GameProfile(buffer.readUUID(), buffer.readUtf(16));
                PropertyMap propertyMap = gameProfile.getProperties();
                buffer.readWithCount(friendlyByteBuf -> {
                    String string = friendlyByteBuf.readUtf();
                    String string2 = friendlyByteBuf.readUtf();
                    if (friendlyByteBuf.readBoolean()) {
                        String string3 = friendlyByteBuf.readUtf();
                        propertyMap.put(string, new Property(string, string2, string3));
                    } else {
                        propertyMap.put(string, new Property(string, string2));
                    }
                });
                GameType gameType = GameType.byId(buffer.readVarInt());
                int i = buffer.readVarInt();
                Component component = ClientboundPlayerInfoPacket.readDisplayName(buffer);
                return new ClientboundPlayerInfoPacket.PlayerUpdate(gameProfile, i, gameType, component);
            }

            @Override
            protected void write(FriendlyByteBuf buffer, ClientboundPlayerInfoPacket.PlayerUpdate updateData) {
                buffer.writeUUID(updateData.getProfile().getId());
                buffer.writeUtf(updateData.getProfile().getName());
                buffer.writeCollection(updateData.getProfile().getProperties().values(), (friendlyByteBuf, property) -> {
                    friendlyByteBuf.writeUtf(property.getName());
                    friendlyByteBuf.writeUtf(property.getValue());
                    if (property.hasSignature()) {
                        friendlyByteBuf.writeBoolean(true);
                        friendlyByteBuf.writeUtf(property.getSignature());
                    } else {
                        friendlyByteBuf.writeBoolean(false);
                    }
                });
                buffer.writeVarInt(updateData.getGameMode().getId());
                buffer.writeVarInt(updateData.getLatency());
                ClientboundPlayerInfoPacket.writeDisplayName(buffer, updateData.getDisplayName());
            }
        },
        UPDATE_GAME_MODE {
            @Override
            protected ClientboundPlayerInfoPacket.PlayerUpdate read(FriendlyByteBuf buffer) {
                GameProfile gameProfile = new GameProfile(buffer.readUUID(), null);
                GameType gameType = GameType.byId(buffer.readVarInt());
                return new ClientboundPlayerInfoPacket.PlayerUpdate(gameProfile, 0, gameType, null);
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
                return new ClientboundPlayerInfoPacket.PlayerUpdate(gameProfile, i, null, null);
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
                Component component = ClientboundPlayerInfoPacket.readDisplayName(buffer);
                return new ClientboundPlayerInfoPacket.PlayerUpdate(gameProfile, 0, null, component);
            }

            @Override
            protected void write(FriendlyByteBuf buffer, ClientboundPlayerInfoPacket.PlayerUpdate updateData) {
                buffer.writeUUID(updateData.getProfile().getId());
                ClientboundPlayerInfoPacket.writeDisplayName(buffer, updateData.getDisplayName());
            }
        },
        REMOVE_PLAYER {
            @Override
            protected ClientboundPlayerInfoPacket.PlayerUpdate read(FriendlyByteBuf buffer) {
                GameProfile gameProfile = new GameProfile(buffer.readUUID(), null);
                return new ClientboundPlayerInfoPacket.PlayerUpdate(gameProfile, 0, null, null);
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

        public PlayerUpdate(GameProfile profile, int latency, @Nullable GameType gameMode, @Nullable Component displayName) {
            this.profile = profile;
            this.latency = latency;
            this.gameMode = gameMode;
            this.displayName = displayName;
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

        @Override
        public String toString() {
            return MoreObjects.toStringHelper(this)
                .add("latency", this.latency)
                .add("gameMode", this.gameMode)
                .add("profile", this.profile)
                .add("displayName", this.displayName == null ? null : Component.Serializer.toJson(this.displayName))
                .toString();
        }
    }
}

