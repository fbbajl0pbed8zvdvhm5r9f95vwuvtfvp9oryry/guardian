package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.border.WorldBorder;

public class WorldBorderS2CPacket implements Packet<ClientPlayPacketHandler> {
    private WorldBorderS2CPacket.Type type;
    private int maxSize;
    private double centerX;
    private double centerZ;
    private double sizeLerpTarget;
    private double lerpSize;
    private long lerpTime;
    private int warningTime;
    private int warningBlocks;

    public WorldBorderS2CPacket() {
    }

    public WorldBorderS2CPacket(WorldBorder worldBorder, WorldBorderS2CPacket.Type type) {
        this.type = type;
        this.centerX = worldBorder.getCenterX();
        this.centerZ = worldBorder.getCenterZ();
        this.lerpSize = worldBorder.getLerpSize();
        this.sizeLerpTarget = worldBorder.getSizeLerpTarget();
        this.lerpTime = worldBorder.getLerpTime();
        this.maxSize = worldBorder.getMaxSize();
        this.warningBlocks = worldBorder.getWarningDistance();
        this.warningTime = worldBorder.getWarningTime();
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.type = packetByteBuf.readEnum(WorldBorderS2CPacket.Type.class);
        switch (this.type) {
            case SET_SIZE:
                this.sizeLerpTarget = packetByteBuf.readDouble();
                break;
            case LERP_SIZE:
                this.lerpSize = packetByteBuf.readDouble();
                this.sizeLerpTarget = packetByteBuf.readDouble();
                this.lerpTime = packetByteBuf.readVarLong();
                break;
            case SET_CENTER:
                this.centerX = packetByteBuf.readDouble();
                this.centerZ = packetByteBuf.readDouble();
                break;
            case SET_WARNING_BLOCKS:
                this.warningBlocks = packetByteBuf.readVarInt();
                break;
            case SET_WARNING_TIME:
                this.warningTime = packetByteBuf.readVarInt();
                break;
            case INITIALIZE:
                this.centerX = packetByteBuf.readDouble();
                this.centerZ = packetByteBuf.readDouble();
                this.lerpSize = packetByteBuf.readDouble();
                this.sizeLerpTarget = packetByteBuf.readDouble();
                this.lerpTime = packetByteBuf.readVarLong();
                this.maxSize = packetByteBuf.readVarInt();
                this.warningBlocks = packetByteBuf.readVarInt();
                this.warningTime = packetByteBuf.readVarInt();
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeEnum(this.type);
        switch (this.type) {
            case SET_SIZE:
                packetByteBuf.writeDouble(this.sizeLerpTarget);
                break;
            case LERP_SIZE:
                packetByteBuf.writeDouble(this.lerpSize);
                packetByteBuf.writeDouble(this.sizeLerpTarget);
                packetByteBuf.writeVarLong(this.lerpTime);
                break;
            case SET_CENTER:
                packetByteBuf.writeDouble(this.centerX);
                packetByteBuf.writeDouble(this.centerZ);
                break;
            case SET_WARNING_BLOCKS:
                packetByteBuf.writeVarInt(this.warningBlocks);
                break;
            case SET_WARNING_TIME:
                packetByteBuf.writeVarInt(this.warningTime);
                break;
            case INITIALIZE:
                packetByteBuf.writeDouble(this.centerX);
                packetByteBuf.writeDouble(this.centerZ);
                packetByteBuf.writeDouble(this.lerpSize);
                packetByteBuf.writeDouble(this.sizeLerpTarget);
                packetByteBuf.writeVarLong(this.lerpTime);
                packetByteBuf.writeVarInt(this.maxSize);
                packetByteBuf.writeVarInt(this.warningBlocks);
                packetByteBuf.writeVarInt(this.warningTime);
        }
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleWorldBorder(this);
    }

    @Environment(EnvType.CLIENT)
    public void apply(WorldBorder worldBorder) {
        switch (this.type) {
            case SET_SIZE:
                worldBorder.setSize(this.sizeLerpTarget);
                break;
            case LERP_SIZE:
                worldBorder.setSize(this.lerpSize, this.sizeLerpTarget, this.lerpTime);
                break;
            case SET_CENTER:
                worldBorder.setCenter(this.centerX, this.centerZ);
                break;
            case SET_WARNING_BLOCKS:
                worldBorder.setWarningDistance(this.warningBlocks);
                break;
            case SET_WARNING_TIME:
                worldBorder.setWarningTime(this.warningTime);
                break;
            case INITIALIZE:
                worldBorder.setCenter(this.centerX, this.centerZ);
                if (this.lerpTime > 0L) {
                    worldBorder.setSize(this.lerpSize, this.sizeLerpTarget, this.lerpTime);
                } else {
                    worldBorder.setSize(this.sizeLerpTarget);
                }

                worldBorder.setMaxSize(this.maxSize);
                worldBorder.setWarningDistance(this.warningBlocks);
                worldBorder.setWarningTime(this.warningTime);
        }
    }

    public enum Type {
        SET_SIZE,
        LERP_SIZE,
        SET_CENTER,
        INITIALIZE,
        SET_WARNING_TIME,
        SET_WARNING_BLOCKS;
    }
}

