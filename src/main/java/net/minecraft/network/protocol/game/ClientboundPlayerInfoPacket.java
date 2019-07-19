package net.minecraft.network.protocol.game;

import com.google.common.base.MoreObjects;
import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;

public class ClientboundPlayerInfoPacket implements Packet<ClientGamePacketListener> {
    private Action action;
    private final List<PlayerUpdate> entries = Lists.newArrayList();

    public ClientboundPlayerInfoPacket() {
    }

    public ClientboundPlayerInfoPacket(Action action, ServerPlayer... serverPlayers) {
        this.action = action;
        ServerPlayer[] var3 = serverPlayers;
        int var4 = serverPlayers.length;

        for(int var5 = 0; var5 < var4; ++var5) {
            ServerPlayer serverPlayer = var3[var5];
            this.entries.add(new PlayerUpdate(serverPlayer.getGameProfile(), serverPlayer.latency, serverPlayer.gameMode.getGameModeForPlayer(), serverPlayer.getTabListDisplayName()));
        }

    }

    public ClientboundPlayerInfoPacket(Action action, Iterable<ServerPlayer> iterable) {
        this.action = action;
        Iterator var3 = iterable.iterator();

        while(var3.hasNext()) {
            ServerPlayer serverPlayer = (ServerPlayer)var3.next();
            this.entries.add(new PlayerUpdate(serverPlayer.getGameProfile(), serverPlayer.latency, serverPlayer.gameMode.getGameModeForPlayer(), serverPlayer.getTabListDisplayName()));
        }

    }

    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.action = (Action)friendlyByteBuf.readEnum(Action.class);
        int i = friendlyByteBuf.readVarInt();

        for(int j = 0; j < i; ++j) {
            GameProfile gameProfile = null;
            int k = 0;
            GameType gameType = null;
            Component component = null;
            switch (this.action) {
                case ADD_PLAYER:
                    gameProfile = new GameProfile(friendlyByteBuf.readUUID(), friendlyByteBuf.readUtf(16));
                    int l = friendlyByteBuf.readVarInt();
                    int m = 0;

                    for(; m < l; ++m) {
                        String string = friendlyByteBuf.readUtf(32767);
                        String string2 = friendlyByteBuf.readUtf(32767);
                        if (friendlyByteBuf.readBoolean()) {
                            gameProfile.getProperties().put(string, new Property(string, string2, friendlyByteBuf.readUtf(32767)));
                        } else {
                            gameProfile.getProperties().put(string, new Property(string, string2));
                        }
                    }

                    gameType = GameType.byId(friendlyByteBuf.readVarInt());
                    k = friendlyByteBuf.readVarInt();
                    if (friendlyByteBuf.readBoolean()) {
                        component = friendlyByteBuf.readComponent();
                    }
                    break;
                case UPDATE_GAME_MODE:
                    gameProfile = new GameProfile(friendlyByteBuf.readUUID(), (String)null);
                    gameType = GameType.byId(friendlyByteBuf.readVarInt());
                    break;
                case UPDATE_LATENCY:
                    gameProfile = new GameProfile(friendlyByteBuf.readUUID(), (String)null);
                    k = friendlyByteBuf.readVarInt();
                    break;
                case UPDATE_DISPLAY_NAME:
                    gameProfile = new GameProfile(friendlyByteBuf.readUUID(), (String)null);
                    if (friendlyByteBuf.readBoolean()) {
                        component = friendlyByteBuf.readComponent();
                    }
                    break;
                case REMOVE_PLAYER:
                    gameProfile = new GameProfile(friendlyByteBuf.readUUID(), (String)null);
            }

            this.entries.add(new PlayerUpdate(gameProfile, k, gameType, component));
        }

    }

    public void write(FriendlyByteBuf friendlyByteBuf) throws IOException {
        friendlyByteBuf.writeEnum(this.action);
        friendlyByteBuf.writeVarInt(this.entries.size());
        Iterator var2 = this.entries.iterator();

        while(true) {
            while(var2.hasNext()) {
                PlayerUpdate playerUpdate = (PlayerUpdate)var2.next();
                switch (this.action) {
                    case ADD_PLAYER:
                        friendlyByteBuf.writeUUID(playerUpdate.getProfile().getId());
                        friendlyByteBuf.writeUtf(playerUpdate.getProfile().getName());
                        friendlyByteBuf.writeVarInt(playerUpdate.getProfile().getProperties().size());
                        Iterator var4 = playerUpdate.getProfile().getProperties().values().iterator();

                        while(var4.hasNext()) {
                            Property property = (Property)var4.next();
                            friendlyByteBuf.writeUtf(property.getName());
                            friendlyByteBuf.writeUtf(property.getValue());
                            if (property.hasSignature()) {
                                friendlyByteBuf.writeBoolean(true);
                                friendlyByteBuf.writeUtf(property.getSignature());
                            } else {
                                friendlyByteBuf.writeBoolean(false);
                            }
                        }

                        friendlyByteBuf.writeVarInt(playerUpdate.getGameMode().getId());
                        friendlyByteBuf.writeVarInt(playerUpdate.getLatency());
                        if (playerUpdate.getDisplayName() == null) {
                            friendlyByteBuf.writeBoolean(false);
                        } else {
                            friendlyByteBuf.writeBoolean(true);
                            friendlyByteBuf.writeComponent(playerUpdate.getDisplayName());
                        }
                        break;
                    case UPDATE_GAME_MODE:
                        friendlyByteBuf.writeUUID(playerUpdate.getProfile().getId());
                        friendlyByteBuf.writeVarInt(playerUpdate.getGameMode().getId());
                        break;
                    case UPDATE_LATENCY:
                        friendlyByteBuf.writeUUID(playerUpdate.getProfile().getId());
                        friendlyByteBuf.writeVarInt(playerUpdate.getLatency());
                        break;
                    case UPDATE_DISPLAY_NAME:
                        friendlyByteBuf.writeUUID(playerUpdate.getProfile().getId());
                        if (playerUpdate.getDisplayName() == null) {
                            friendlyByteBuf.writeBoolean(false);
                        } else {
                            friendlyByteBuf.writeBoolean(true);
                            friendlyByteBuf.writeComponent(playerUpdate.getDisplayName());
                        }
                        break;
                    case REMOVE_PLAYER:
                        friendlyByteBuf.writeUUID(playerUpdate.getProfile().getId());
                }
            }

            return;
        }
    }

    public void handle(ClientGamePacketListener clientGamePacketListener) {
        clientGamePacketListener.handlePlayerInfo(this);
    }

    @Environment(EnvType.CLIENT)
    public List<PlayerUpdate> getEntries() {
        return this.entries;
    }

    @Environment(EnvType.CLIENT)
    public Action getAction() {
        return this.action;
    }

    public String toString() {
        return MoreObjects.toStringHelper((Object)this).add("action", this.action).add("entries", this.entries).toString();
    }

    public class PlayerUpdate {
        private final int latency;
        private final GameType gameMode;
        private final GameProfile profile;
        private final Component displayName;

        public PlayerUpdate(GameProfile gameProfile, int i, GameType gameType, @Nullable Component component) {
            this.profile = gameProfile;
            this.latency = i;
            this.gameMode = gameType;
            this.displayName = component;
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

        public String toString() {
            return MoreObjects.toStringHelper((Object)this).add("latency", this.latency).add("gameMode", this.gameMode).add("profile", this.profile).add("displayName", this.displayName == null ? null : Component.Serializer.toJson(this.displayName)).toString();
        }
    }

    public static enum Action {
        ADD_PLAYER,
        UPDATE_GAME_MODE,
        UPDATE_LATENCY,
        UPDATE_DISPLAY_NAME,
        REMOVE_PLAYER;
    }
}

