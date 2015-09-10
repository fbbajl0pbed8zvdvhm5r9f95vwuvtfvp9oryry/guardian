package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.text.Text;
import net.minecraft.world.BossEvent;

public class BossEventS2CPacket implements Packet<ClientPlayPacketHandler> {
    private UUID id;
    private BossEventS2CPacket.Action action;
    private Text name;
    private float progress;
    private BossEvent.BossBarColor color;
    private BossEvent.BossBarOverlay overlay;
    private boolean hasScreenEffects;
    private boolean hasMusic;
    private boolean hasFog;

    public BossEventS2CPacket() {
    }

    public BossEventS2CPacket(BossEventS2CPacket.Action action, BossEvent bossEvent) {
        this.action = action;
        this.id = bossEvent.getId();
        this.name = bossEvent.getName();
        this.progress = bossEvent.getProgress();
        this.color = bossEvent.getColor();
        this.overlay = bossEvent.getOverlay();
        this.hasScreenEffects = bossEvent.hasScreenEffects();
        this.hasMusic = bossEvent.hasMusic();
        this.hasFog = bossEvent.hasFog();
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.id = packetByteBuf.readUuid();
        this.action = packetByteBuf.readEnum(BossEventS2CPacket.Action.class);
        switch (this.action) {
            case ADD:
                this.name = packetByteBuf.readText();
                this.progress = packetByteBuf.readFloat();
                this.color = packetByteBuf.readEnum(BossEvent.BossBarColor.class);
                this.overlay = packetByteBuf.readEnum(BossEvent.BossBarOverlay.class);
                this.decodeProperties(packetByteBuf.readUnsignedByte());
            case REMOVE:
            default:
                break;
            case UPDATE_PCT:
                this.progress = packetByteBuf.readFloat();
                break;
            case UPDATE_NAME:
                this.name = packetByteBuf.readText();
                break;
            case UPDATE_STYLE:
                this.color = packetByteBuf.readEnum(BossEvent.BossBarColor.class);
                this.overlay = packetByteBuf.readEnum(BossEvent.BossBarOverlay.class);
                break;
            case UPDATE_PROPERTIES:
                this.decodeProperties(packetByteBuf.readUnsignedByte());
        }
    }

    private void decodeProperties(int i) {
        this.hasScreenEffects = (i & 1) > 0;
        this.hasMusic = (i & 2) > 0;
        this.hasFog = (i & 2) > 0;
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeUuid(this.id);
        packetByteBuf.writeEnum(this.action);
        switch (this.action) {
            case ADD:
                packetByteBuf.writeText(this.name);
                packetByteBuf.writeFloat(this.progress);
                packetByteBuf.writeEnum(this.color);
                packetByteBuf.writeEnum(this.overlay);
                packetByteBuf.writeByte(this.encodeProperties());
            case REMOVE:
            default:
                break;
            case UPDATE_PCT:
                packetByteBuf.writeFloat(this.progress);
                break;
            case UPDATE_NAME:
                packetByteBuf.writeText(this.name);
                break;
            case UPDATE_STYLE:
                packetByteBuf.writeEnum(this.color);
                packetByteBuf.writeEnum(this.overlay);
                break;
            case UPDATE_PROPERTIES:
                packetByteBuf.writeByte(this.encodeProperties());
        }
    }

    private int encodeProperties() {
        int i = 0;
        if (this.hasScreenEffects) {
            i |= 1;
        }

        if (this.hasMusic) {
            i |= 2;
        }

        if (this.hasFog) {
            i |= 2;
        }

        return i;
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleBossEvent(this);
    }

    @Environment(EnvType.CLIENT)
    public UUID getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public BossEventS2CPacket.Action getAction() {
        return this.action;
    }

    @Environment(EnvType.CLIENT)
    public Text getName() {
        return this.name;
    }

    @Environment(EnvType.CLIENT)
    public float getProgress() {
        return this.progress;
    }

    @Environment(EnvType.CLIENT)
    public BossEvent.BossBarColor getColor() {
        return this.color;
    }

    @Environment(EnvType.CLIENT)
    public BossEvent.BossBarOverlay getOverlay() {
        return this.overlay;
    }

    @Environment(EnvType.CLIENT)
    public boolean hasScreenEffects() {
        return this.hasScreenEffects;
    }

    @Environment(EnvType.CLIENT)
    public boolean hasMusic() {
        return this.hasMusic;
    }

    @Environment(EnvType.CLIENT)
    public boolean hasFog() {
        return this.hasFog;
    }

    public enum Action {
        ADD,
        REMOVE,
        UPDATE_PCT,
        UPDATE_NAME,
        UPDATE_STYLE,
        UPDATE_PROPERTIES;
    }
}

