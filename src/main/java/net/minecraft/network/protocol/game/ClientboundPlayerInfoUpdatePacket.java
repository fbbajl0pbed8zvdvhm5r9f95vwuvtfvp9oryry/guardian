package net.minecraft.network.protocol.game;

import com.google.common.base.MoreObjects;
import com.mojang.authlib.GameProfile;
import java.util.Collection;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.Optionull;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.RemoteChatSession;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;

public class ClientboundPlayerInfoUpdatePacket implements Packet<ClientGamePacketListener> {
    private final EnumSet<Action> actions;
    private final List<Entry> entries;

    public ClientboundPlayerInfoUpdatePacket(EnumSet<Action> enumSet, Collection<ServerPlayer> collection) {
        this.actions = enumSet;
        this.entries = collection.stream().map(Entry::new).toList();
    }

    public ClientboundPlayerInfoUpdatePacket(Action action, ServerPlayer serverPlayer) {
        this.actions = EnumSet.of(action);
        this.entries = List.of(new Entry(serverPlayer));
    }

    public static ClientboundPlayerInfoUpdatePacket createPlayerInitializing(Collection<ServerPlayer> collection) {
        EnumSet<Action> enumSet = EnumSet.of(ClientboundPlayerInfoUpdatePacket.Action.ADD_PLAYER, ClientboundPlayerInfoUpdatePacket.Action.INITIALIZE_CHAT, ClientboundPlayerInfoUpdatePacket.Action.UPDATE_GAME_MODE, ClientboundPlayerInfoUpdatePacket.Action.UPDATE_LISTED, ClientboundPlayerInfoUpdatePacket.Action.UPDATE_LATENCY, ClientboundPlayerInfoUpdatePacket.Action.UPDATE_DISPLAY_NAME);
        return new ClientboundPlayerInfoUpdatePacket(enumSet, collection);
    }

    public ClientboundPlayerInfoUpdatePacket(FriendlyByteBuf friendlyByteBuf) {
        this.actions = friendlyByteBuf.readEnumSet(Action.class);
        this.entries = friendlyByteBuf.readList((friendlyByteBufx) -> {
            EntryBuilder entryBuilder = new EntryBuilder(friendlyByteBufx.readUUID());
            Iterator var3 = this.actions.iterator();

            while(var3.hasNext()) {
                Action action = (Action)var3.next();
                action.reader.read(entryBuilder, friendlyByteBufx);
            }

            return entryBuilder.build();
        });
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeEnumSet(this.actions, Action.class);
        friendlyByteBuf.writeCollection(this.entries, (friendlyByteBufx, entry) -> {
            friendlyByteBufx.writeUUID(entry.profileId());
            Iterator var3 = this.actions.iterator();

            while(var3.hasNext()) {
                Action action = (Action)var3.next();
                action.writer.write(friendlyByteBufx, entry);
            }

        });
    }

    public void handle(ClientGamePacketListener clientGamePacketListener) {
        clientGamePacketListener.handlePlayerInfoUpdate(this);
    }

    public EnumSet<Action> actions() {
        return this.actions;
    }

    public List<Entry> entries() {
        return this.entries;
    }

    public List<Entry> newEntries() {
        return this.actions.contains(ClientboundPlayerInfoUpdatePacket.Action.ADD_PLAYER) ? this.entries : List.of();
    }

    public String toString() {
        return MoreObjects.toStringHelper((Object)this).add("actions", this.actions).add("entries", this.entries).toString();
    }

    public static record Entry(UUID profileId, @Nullable GameProfile profile, boolean listed, int latency, GameType gameMode, @Nullable Component displayName, @Nullable RemoteChatSession.Data chatSession) {
        Entry(ServerPlayer serverPlayer) {
            this(serverPlayer.getUUID(), serverPlayer.getGameProfile(), true, serverPlayer.connection.latency(), serverPlayer.gameMode.getGameModeForPlayer(), serverPlayer.getTabListDisplayName(), (RemoteChatSession.Data)Optionull.map(serverPlayer.getChatSession(), RemoteChatSession::asData));
        }

        public Entry(UUID uUID, @Nullable GameProfile gameProfile, boolean bl, int i, GameType gameType, @Nullable Component component, @Nullable RemoteChatSession.Data data) {
            this.profileId = uUID;
            this.profile = gameProfile;
            this.listed = bl;
            this.latency = i;
            this.gameMode = gameType;
            this.displayName = component;
            this.chatSession = data;
        }

        public UUID profileId() {
            return this.profileId;
        }

        @Nullable
        public GameProfile profile() {
            return this.profile;
        }

        public boolean listed() {
            return this.listed;
        }

        public int latency() {
            return this.latency;
        }

        public GameType gameMode() {
            return this.gameMode;
        }

        @Nullable
        public Component displayName() {
            return this.displayName;
        }

        @Nullable
        public RemoteChatSession.Data chatSession() {
            return this.chatSession;
        }
    }

    public static enum Action {
        ADD_PLAYER((entryBuilder, friendlyByteBuf) -> {
            GameProfile gameProfile = new GameProfile(entryBuilder.profileId, friendlyByteBuf.readUtf(16));
            gameProfile.getProperties().putAll(friendlyByteBuf.readGameProfileProperties());
            entryBuilder.profile = gameProfile;
        }, (friendlyByteBuf, entry) -> {
            GameProfile gameProfile = (GameProfile)Objects.requireNonNull(entry.profile());
            friendlyByteBuf.writeUtf(gameProfile.getName(), 16);
            friendlyByteBuf.writeGameProfileProperties(gameProfile.getProperties());
        }),
        INITIALIZE_CHAT((entryBuilder, friendlyByteBuf) -> {
            entryBuilder.chatSession = (RemoteChatSession.Data)friendlyByteBuf.readNullable(RemoteChatSession.Data::read);
        }, (friendlyByteBuf, entry) -> {
            friendlyByteBuf.writeNullable(entry.chatSession, RemoteChatSession.Data::write);
        }),
        UPDATE_GAME_MODE((entryBuilder, friendlyByteBuf) -> {
            entryBuilder.gameMode = GameType.byId(friendlyByteBuf.readVarInt());
        }, (friendlyByteBuf, entry) -> {
            friendlyByteBuf.writeVarInt(entry.gameMode().getId());
        }),
        UPDATE_LISTED((entryBuilder, friendlyByteBuf) -> {
            entryBuilder.listed = friendlyByteBuf.readBoolean();
        }, (friendlyByteBuf, entry) -> {
            friendlyByteBuf.writeBoolean(entry.listed());
        }),
        UPDATE_LATENCY((entryBuilder, friendlyByteBuf) -> {
            entryBuilder.latency = friendlyByteBuf.readVarInt();
        }, (friendlyByteBuf, entry) -> {
            friendlyByteBuf.writeVarInt(entry.latency());
        }),
        UPDATE_DISPLAY_NAME((entryBuilder, friendlyByteBuf) -> {
            entryBuilder.displayName = (Component)friendlyByteBuf.readNullable(FriendlyByteBuf::readComponentTrusted);
        }, (friendlyByteBuf, entry) -> {
            friendlyByteBuf.writeNullable(entry.displayName(), FriendlyByteBuf::writeComponent);
        });

        final Reader reader;
        final Writer writer;

        private Action(Reader reader, Writer writer) {
            this.reader = reader;
            this.writer = writer;
        }

        public interface Reader {
            void read(EntryBuilder var1, FriendlyByteBuf var2);
        }

        public interface Writer {
            void write(FriendlyByteBuf var1, Entry var2);
        }
    }

    private static class EntryBuilder {
        final UUID profileId;
        @Nullable
        GameProfile profile;
        boolean listed;
        int latency;
        GameType gameMode;
        @Nullable
        Component displayName;
        @Nullable
        RemoteChatSession.Data chatSession;

        EntryBuilder(UUID uUID) {
            this.gameMode = GameType.DEFAULT_MODE;
            this.profileId = uUID;
        }

        Entry build() {
            return new Entry(this.profileId, this.profile, this.listed, this.latency, this.gameMode, this.displayName, this.chatSession);
        }
    }
}

