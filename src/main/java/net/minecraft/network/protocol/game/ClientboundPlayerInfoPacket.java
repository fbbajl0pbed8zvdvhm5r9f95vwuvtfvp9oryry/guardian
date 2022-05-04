package net.minecraft.network.protocol.game;

import com.google.common.base.MoreObjects;
import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.ProfilePublicKey;
import net.minecraft.world.level.GameType;

public class ClientboundPlayerInfoPacket implements Packet<ClientGamePacketListener> {
    private final Action action;
    private final List<PlayerUpdate> entries;

    public ClientboundPlayerInfoPacket(Action action, ServerPlayer... serverPlayers) {
        this.action = action;
        this.entries = Lists.newArrayListWithCapacity(serverPlayers.length);
        ServerPlayer[] var3 = serverPlayers;
        int var4 = serverPlayers.length;

        for(int var5 = 0; var5 < var4; ++var5) {
            ServerPlayer serverPlayer = var3[var5];
            this.entries.add(createPlayerUpdate(serverPlayer));
        }

    }

    public ClientboundPlayerInfoPacket(Action action, Collection<ServerPlayer> collection) {
        this.action = action;
        this.entries = Lists.newArrayListWithCapacity(collection.size());
        Iterator var3 = collection.iterator();

        while(var3.hasNext()) {
            ServerPlayer serverPlayer = (ServerPlayer)var3.next();
            this.entries.add(createPlayerUpdate(serverPlayer));
        }

    }

    public ClientboundPlayerInfoPacket(FriendlyByteBuf friendlyByteBuf) {
        this.action = (Action)friendlyByteBuf.readEnum(Action.class);
        Action var10002 = this.action;
        Objects.requireNonNull(var10002);
        this.entries = friendlyByteBuf.readList(var10002::read);
    }

    private static PlayerUpdate createPlayerUpdate(ServerPlayer serverPlayer) {
        ProfilePublicKey profilePublicKey = serverPlayer.getProfilePublicKey();
        ProfilePublicKey.Data data = profilePublicKey != null ? profilePublicKey.data() : null;
        return new PlayerUpdate(serverPlayer.getGameProfile(), serverPlayer.latency, serverPlayer.gameMode.getGameModeForPlayer(), serverPlayer.getTabListDisplayName(), data);
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeEnum(this.action);
        List var10001 = this.entries;
        Action var10002 = this.action;
        Objects.requireNonNull(var10002);
        friendlyByteBuf.writeCollection(var10001, var10002::write);
    }

    public void handle(ClientGamePacketListener clientGamePacketListener) {
        clientGamePacketListener.handlePlayerInfo(this);
    }

    public List<PlayerUpdate> getEntries() {
        return this.entries;
    }

    public Action getAction() {
        return this.action;
    }

    public String toString() {
        return MoreObjects.toStringHelper((Object)this).add("action", this.action).add("entries", this.entries).toString();
    }

    public static enum Action {
        ADD_PLAYER {
            protected PlayerUpdate read(FriendlyByteBuf friendlyByteBuf) {
                GameProfile gameProfile = friendlyByteBuf.readGameProfile();
                GameType gameType = GameType.byId(friendlyByteBuf.readVarInt());
                int i = friendlyByteBuf.readVarInt();
                Component component = (Component)friendlyByteBuf.readNullable(FriendlyByteBuf::readComponent);
                ProfilePublicKey.Data data = (ProfilePublicKey.Data)friendlyByteBuf.readNullable((friendlyByteBufx) -> {
                    return (ProfilePublicKey.Data)friendlyByteBufx.readWithCodec(ProfilePublicKey.Data.CODEC);
                });
                return new PlayerUpdate(gameProfile, i, gameType, component, data);
            }

            protected void write(FriendlyByteBuf friendlyByteBuf, PlayerUpdate playerUpdate) {
                friendlyByteBuf.writeGameProfile(playerUpdate.getProfile());
                friendlyByteBuf.writeVarInt(playerUpdate.getGameMode().getId());
                friendlyByteBuf.writeVarInt(playerUpdate.getLatency());
                friendlyByteBuf.writeNullable(playerUpdate.getDisplayName(), FriendlyByteBuf::writeComponent);
                friendlyByteBuf.writeNullable(playerUpdate.getProfilePublicKey(), (friendlyByteBufx, data) -> {
                    friendlyByteBufx.writeWithCodec(ProfilePublicKey.Data.CODEC, data);
                });
            }
        },
        UPDATE_GAME_MODE {
            protected PlayerUpdate read(FriendlyByteBuf friendlyByteBuf) {
                GameProfile gameProfile = new GameProfile(friendlyByteBuf.readUUID(), (String)null);
                GameType gameType = GameType.byId(friendlyByteBuf.readVarInt());
                return new PlayerUpdate(gameProfile, 0, gameType, (Component)null, (ProfilePublicKey.Data)null);
            }

            protected void write(FriendlyByteBuf friendlyByteBuf, PlayerUpdate playerUpdate) {
                friendlyByteBuf.writeUUID(playerUpdate.getProfile().getId());
                friendlyByteBuf.writeVarInt(playerUpdate.getGameMode().getId());
            }
        },
        UPDATE_LATENCY {
            protected PlayerUpdate read(FriendlyByteBuf friendlyByteBuf) {
                GameProfile gameProfile = new GameProfile(friendlyByteBuf.readUUID(), (String)null);
                int i = friendlyByteBuf.readVarInt();
                return new PlayerUpdate(gameProfile, i, (GameType)null, (Component)null, (ProfilePublicKey.Data)null);
            }

            protected void write(FriendlyByteBuf friendlyByteBuf, PlayerUpdate playerUpdate) {
                friendlyByteBuf.writeUUID(playerUpdate.getProfile().getId());
                friendlyByteBuf.writeVarInt(playerUpdate.getLatency());
            }
        },
        UPDATE_DISPLAY_NAME {
            protected PlayerUpdate read(FriendlyByteBuf friendlyByteBuf) {
                GameProfile gameProfile = new GameProfile(friendlyByteBuf.readUUID(), (String)null);
                Component component = (Component)friendlyByteBuf.readNullable(FriendlyByteBuf::readComponent);
                return new PlayerUpdate(gameProfile, 0, (GameType)null, component, (ProfilePublicKey.Data)null);
            }

            protected void write(FriendlyByteBuf friendlyByteBuf, PlayerUpdate playerUpdate) {
                friendlyByteBuf.writeUUID(playerUpdate.getProfile().getId());
                friendlyByteBuf.writeNullable(playerUpdate.getDisplayName(), FriendlyByteBuf::writeComponent);
            }
        },
        REMOVE_PLAYER {
            protected PlayerUpdate read(FriendlyByteBuf friendlyByteBuf) {
                GameProfile gameProfile = new GameProfile(friendlyByteBuf.readUUID(), (String)null);
                return new PlayerUpdate(gameProfile, 0, (GameType)null, (Component)null, (ProfilePublicKey.Data)null);
            }

            protected void write(FriendlyByteBuf friendlyByteBuf, PlayerUpdate playerUpdate) {
                friendlyByteBuf.writeUUID(playerUpdate.getProfile().getId());
            }
        };

        protected abstract PlayerUpdate read(FriendlyByteBuf var1);

        protected abstract void write(FriendlyByteBuf var1, PlayerUpdate var2);
    }

    public static class PlayerUpdate {
        private final int latency;
        private final GameType gameMode;
        private final GameProfile profile;
        @Nullable
        private final Component displayName;
        @Nullable
        private final ProfilePublicKey.Data profilePublicKey;

        public PlayerUpdate(GameProfile gameProfile, int i, @Nullable GameType gameType, @Nullable Component component, @Nullable ProfilePublicKey.Data data) {
            this.profile = gameProfile;
            this.latency = i;
            this.gameMode = gameType;
            this.displayName = component;
            this.profilePublicKey = data;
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

        public String toString() {
            return MoreObjects.toStringHelper((Object)this).add("latency", this.latency).add("gameMode", this.gameMode).add("profile", this.profile).add("displayName", this.displayName == null ? null : Component.Serializer.toJson(this.displayName)).add("profilePublicKey", this.profilePublicKey).toString();
        }
    }
}

