package net.minecraft.network.protocol.game;

import java.util.UUID;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.BossEvent;

public class ClientboundBossEventPacket implements Packet<ClientGamePacketListener> {
    private final UUID id;
    private final Operation operation;
    private static final Operation REMOVE_OPERATION = new Operation() {
        public OperationType getType() {
            return ClientboundBossEventPacket.OperationType.REMOVE;
        }

        @Environment(EnvType.CLIENT)
        public void dispatch(UUID uUID, Handler handler) {
            handler.remove(uUID);
        }

        public void write(FriendlyByteBuf friendlyByteBuf) {
        }
    };

    private ClientboundBossEventPacket(UUID uUID, Operation operation) {
        this.id = uUID;
        this.operation = operation;
    }

    public ClientboundBossEventPacket(FriendlyByteBuf friendlyByteBuf) {
        this.id = friendlyByteBuf.readUUID();
        OperationType operationType = (OperationType)friendlyByteBuf.readEnum(OperationType.class);
        this.operation = (Operation)operationType.reader.apply(friendlyByteBuf);
    }

    public static ClientboundBossEventPacket createAddPacket(BossEvent bossEvent) {
        return new ClientboundBossEventPacket(bossEvent.getId(), new AddOperation(bossEvent));
    }

    public static ClientboundBossEventPacket createRemovePacket(UUID uUID) {
        return new ClientboundBossEventPacket(uUID, REMOVE_OPERATION);
    }

    public static ClientboundBossEventPacket createUpdateProgressPacket(BossEvent bossEvent) {
        return new ClientboundBossEventPacket(bossEvent.getId(), new UpdateProgressOperation(bossEvent.getProgress()));
    }

    public static ClientboundBossEventPacket createUpdateNamePacket(BossEvent bossEvent) {
        return new ClientboundBossEventPacket(bossEvent.getId(), new UpdateNameOperation(bossEvent.getName()));
    }

    public static ClientboundBossEventPacket createUpdateStylePacket(BossEvent bossEvent) {
        return new ClientboundBossEventPacket(bossEvent.getId(), new UpdateStyleOperation(bossEvent.getColor(), bossEvent.getOverlay()));
    }

    public static ClientboundBossEventPacket createUpdatePropertiesPacket(BossEvent bossEvent) {
        return new ClientboundBossEventPacket(bossEvent.getId(), new UpdatePropertiesOperation(bossEvent.shouldDarkenScreen(), bossEvent.shouldPlayBossMusic(), bossEvent.shouldCreateWorldFog()));
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeUUID(this.id);
        friendlyByteBuf.writeEnum(this.operation.getType());
        this.operation.write(friendlyByteBuf);
    }

    private static int encodeProperties(boolean bl, boolean bl2, boolean bl3) {
        int i = 0;
        if (bl) {
            i |= 1;
        }

        if (bl2) {
            i |= 2;
        }

        if (bl3) {
            i |= 4;
        }

        return i;
    }

    public void handle(ClientGamePacketListener clientGamePacketListener) {
        clientGamePacketListener.handleBossUpdate(this);
    }

    @Environment(EnvType.CLIENT)
    public void dispatch(Handler handler) {
        this.operation.dispatch(this.id, handler);
    }

    static class UpdatePropertiesOperation implements Operation {
        private final boolean darkenScreen;
        private final boolean playMusic;
        private final boolean createWorldFog;

        private UpdatePropertiesOperation(boolean bl, boolean bl2, boolean bl3) {
            this.darkenScreen = bl;
            this.playMusic = bl2;
            this.createWorldFog = bl3;
        }

        private UpdatePropertiesOperation(FriendlyByteBuf friendlyByteBuf) {
            int i = friendlyByteBuf.readUnsignedByte();
            this.darkenScreen = (i & 1) > 0;
            this.playMusic = (i & 2) > 0;
            this.createWorldFog = (i & 4) > 0;
        }

        public OperationType getType() {
            return ClientboundBossEventPacket.OperationType.UPDATE_PROPERTIES;
        }

        @Environment(EnvType.CLIENT)
        public void dispatch(UUID uUID, Handler handler) {
            handler.updateProperties(uUID, this.darkenScreen, this.playMusic, this.createWorldFog);
        }

        public void write(FriendlyByteBuf friendlyByteBuf) {
            friendlyByteBuf.writeByte(ClientboundBossEventPacket.encodeProperties(this.darkenScreen, this.playMusic, this.createWorldFog));
        }
    }

    static class UpdateStyleOperation implements Operation {
        private final BossEvent.BossBarColor color;
        private final BossEvent.BossBarOverlay overlay;

        private UpdateStyleOperation(BossEvent.BossBarColor bossBarColor, BossEvent.BossBarOverlay bossBarOverlay) {
            this.color = bossBarColor;
            this.overlay = bossBarOverlay;
        }

        private UpdateStyleOperation(FriendlyByteBuf friendlyByteBuf) {
            this.color = (BossEvent.BossBarColor)friendlyByteBuf.readEnum(BossEvent.BossBarColor.class);
            this.overlay = (BossEvent.BossBarOverlay)friendlyByteBuf.readEnum(BossEvent.BossBarOverlay.class);
        }

        public OperationType getType() {
            return ClientboundBossEventPacket.OperationType.UPDATE_STYLE;
        }

        @Environment(EnvType.CLIENT)
        public void dispatch(UUID uUID, Handler handler) {
            handler.updateStyle(uUID, this.color, this.overlay);
        }

        public void write(FriendlyByteBuf friendlyByteBuf) {
            friendlyByteBuf.writeEnum(this.color);
            friendlyByteBuf.writeEnum(this.overlay);
        }
    }

    static class UpdateNameOperation implements Operation {
        private final Component name;

        private UpdateNameOperation(Component component) {
            this.name = component;
        }

        private UpdateNameOperation(FriendlyByteBuf friendlyByteBuf) {
            this.name = friendlyByteBuf.readComponent();
        }

        public OperationType getType() {
            return ClientboundBossEventPacket.OperationType.UPDATE_NAME;
        }

        @Environment(EnvType.CLIENT)
        public void dispatch(UUID uUID, Handler handler) {
            handler.updateName(uUID, this.name);
        }

        public void write(FriendlyByteBuf friendlyByteBuf) {
            friendlyByteBuf.writeComponent(this.name);
        }
    }

    static class UpdateProgressOperation implements Operation {
        private final float progress;

        private UpdateProgressOperation(float f) {
            this.progress = f;
        }

        private UpdateProgressOperation(FriendlyByteBuf friendlyByteBuf) {
            this.progress = friendlyByteBuf.readFloat();
        }

        public OperationType getType() {
            return ClientboundBossEventPacket.OperationType.UPDATE_PROGRESS;
        }

        @Environment(EnvType.CLIENT)
        public void dispatch(UUID uUID, Handler handler) {
            handler.updateProgress(uUID, this.progress);
        }

        public void write(FriendlyByteBuf friendlyByteBuf) {
            friendlyByteBuf.writeFloat(this.progress);
        }
    }

    static class AddOperation implements Operation {
        private final Component name;
        private final float progress;
        private final BossEvent.BossBarColor color;
        private final BossEvent.BossBarOverlay overlay;
        private final boolean darkenScreen;
        private final boolean playMusic;
        private final boolean createWorldFog;

        private AddOperation(BossEvent bossEvent) {
            this.name = bossEvent.getName();
            this.progress = bossEvent.getProgress();
            this.color = bossEvent.getColor();
            this.overlay = bossEvent.getOverlay();
            this.darkenScreen = bossEvent.shouldDarkenScreen();
            this.playMusic = bossEvent.shouldPlayBossMusic();
            this.createWorldFog = bossEvent.shouldCreateWorldFog();
        }

        private AddOperation(FriendlyByteBuf friendlyByteBuf) {
            this.name = friendlyByteBuf.readComponent();
            this.progress = friendlyByteBuf.readFloat();
            this.color = (BossEvent.BossBarColor)friendlyByteBuf.readEnum(BossEvent.BossBarColor.class);
            this.overlay = (BossEvent.BossBarOverlay)friendlyByteBuf.readEnum(BossEvent.BossBarOverlay.class);
            int i = friendlyByteBuf.readUnsignedByte();
            this.darkenScreen = (i & 1) > 0;
            this.playMusic = (i & 2) > 0;
            this.createWorldFog = (i & 4) > 0;
        }

        public OperationType getType() {
            return ClientboundBossEventPacket.OperationType.ADD;
        }

        @Environment(EnvType.CLIENT)
        public void dispatch(UUID uUID, Handler handler) {
            handler.add(uUID, this.name, this.progress, this.color, this.overlay, this.darkenScreen, this.playMusic, this.createWorldFog);
        }

        public void write(FriendlyByteBuf friendlyByteBuf) {
            friendlyByteBuf.writeComponent(this.name);
            friendlyByteBuf.writeFloat(this.progress);
            friendlyByteBuf.writeEnum(this.color);
            friendlyByteBuf.writeEnum(this.overlay);
            friendlyByteBuf.writeByte(ClientboundBossEventPacket.encodeProperties(this.darkenScreen, this.playMusic, this.createWorldFog));
        }
    }

    interface Operation {
        OperationType getType();

        @Environment(EnvType.CLIENT)
        void dispatch(UUID var1, Handler var2);

        void write(FriendlyByteBuf var1);
    }

    @Environment(EnvType.CLIENT)
    public interface Handler {
        default void add(UUID uUID, Component component, float f, BossEvent.BossBarColor bossBarColor, BossEvent.BossBarOverlay bossBarOverlay, boolean bl, boolean bl2, boolean bl3) {
        }

        default void remove(UUID uUID) {
        }

        default void updateProgress(UUID uUID, float f) {
        }

        default void updateName(UUID uUID, Component component) {
        }

        default void updateStyle(UUID uUID, BossEvent.BossBarColor bossBarColor, BossEvent.BossBarOverlay bossBarOverlay) {
        }

        default void updateProperties(UUID uUID, boolean bl, boolean bl2, boolean bl3) {
        }
    }

    static enum OperationType {
        ADD((friendlyByteBuf) -> {
            return new AddOperation(friendlyByteBuf);
        }),
        REMOVE((friendlyByteBuf) -> {
            return ClientboundBossEventPacket.REMOVE_OPERATION;
        }),
        UPDATE_PROGRESS((friendlyByteBuf) -> {
            return new UpdateProgressOperation(friendlyByteBuf);
        }),
        UPDATE_NAME((friendlyByteBuf) -> {
            return new UpdateNameOperation(friendlyByteBuf);
        }),
        UPDATE_STYLE((friendlyByteBuf) -> {
            return new UpdateStyleOperation(friendlyByteBuf);
        }),
        UPDATE_PROPERTIES((friendlyByteBuf) -> {
            return new UpdatePropertiesOperation(friendlyByteBuf);
        });

        private final Function<FriendlyByteBuf, Operation> reader;

        private OperationType(Function function) {
            this.reader = function;
        }
    }
}

