package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.border.WorldBorder;

public class WorldBorderS2CPacket extends Packet {
    private WorldBorderS2CPacket__Type type;
    private int maxSize;
    private double centerX;
    private double centerZ;
    private double sizeLerpTarget;
    private double lerpSize;
    private int lerpTime;
    private int warningTime;
    private int warningBlocks;

    public WorldBorderS2CPacket() {
    }

    public WorldBorderS2CPacket(WorldBorder var1, WorldBorderS2CPacket__Type var2) {
        this.type = var2;
        this.centerX = var1.getCenterX();
        this.centerZ = var1.getCenterZ();
        this.lerpSize = var1.getLerpSize();
        this.sizeLerpTarget = var1.getSizeLerpTarget();
        this.lerpTime = var1.getLerpTime();
        this.maxSize = var1.getMaxSize();
        this.warningBlocks = var1.getWarningDistance();
        this.warningTime = var1.getWarningTime();
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.type = WorldBorderS2CPacket__Type.m_09875656()[var1.readVarInt()];
        switch (this.type) {
            case SET_SIZE:
                this.sizeLerpTarget = var1.readDouble();
                break;
            case LERP_SIZE:
                this.lerpSize = var1.readDouble();
                this.sizeLerpTarget = var1.readDouble();
                this.lerpTime = var1.readVarInt();
                break;
            case SET_CENTER:
                this.centerX = var1.readDouble();
                this.centerZ = var1.readDouble();
                break;
            case SET_WARNING_BLOCKS:
                this.warningBlocks = var1.readVarInt();
                break;
            case SET_WARNING_TIME:
                this.warningTime = var1.readVarInt();
                break;
            case INITIALIZE:
                this.centerX = var1.readDouble();
                this.centerZ = var1.readDouble();
                this.lerpSize = var1.readDouble();
                this.sizeLerpTarget = var1.readDouble();
                this.lerpTime = var1.readVarInt();
                this.maxSize = var1.readVarInt();
                this.warningBlocks = var1.readVarInt();
                this.warningTime = var1.readVarInt();
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(WorldBorderS2CPacket__Type.m_86708534(this.type));
        switch (this.type) {
            case SET_SIZE:
                var1.writeDouble(this.sizeLerpTarget);
                break;
            case LERP_SIZE:
                var1.writeDouble(this.lerpSize);
                var1.writeDouble(this.sizeLerpTarget);
                var1.writeVarInt(this.lerpTime);
                break;
            case SET_CENTER:
                var1.writeDouble(this.centerX);
                var1.writeDouble(this.centerZ);
                break;
            case SET_WARNING_BLOCKS:
                var1.writeVarInt(this.warningBlocks);
                break;
            case SET_WARNING_TIME:
                var1.writeVarInt(this.warningTime);
                break;
            case INITIALIZE:
                var1.writeDouble(this.centerX);
                var1.writeDouble(this.centerZ);
                var1.writeDouble(this.lerpSize);
                var1.writeDouble(this.sizeLerpTarget);
                var1.writeVarInt(this.lerpTime);
                var1.writeVarInt(this.maxSize);
                var1.writeVarInt(this.warningBlocks);
                var1.writeVarInt(this.warningTime);
        }
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleWorldBorder(this);
    }

    @Environment(EnvType.CLIENT)
    public void apply(WorldBorder var1) {
        switch (this.type) {
            case SET_SIZE:
                var1.setSize(this.sizeLerpTarget);
                break;
            case LERP_SIZE:
                var1.setSize(this.lerpSize, this.sizeLerpTarget, this.lerpTime);
                break;
            case SET_CENTER:
                var1.setCenter(this.centerX, this.centerZ);
                break;
            case SET_WARNING_BLOCKS:
                var1.setWarningDistance(this.warningBlocks);
                break;
            case SET_WARNING_TIME:
                var1.setWarningTime(this.warningTime);
                break;
            case INITIALIZE:
                var1.setCenter(this.centerX, this.centerZ);
                if (this.lerpTime > 0) {
                    var1.setSize(this.lerpSize, this.sizeLerpTarget, this.lerpTime);
                } else {
                    var1.setSize(this.sizeLerpTarget);
                }

                var1.setMaxSize(this.maxSize);
                var1.setWarningDistance(this.warningBlocks);
                var1.setWarningTime(this.warningTime);
        }
    }
}

