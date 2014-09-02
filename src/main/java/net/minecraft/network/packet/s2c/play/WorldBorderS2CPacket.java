package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2582;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.world.border.WorldBorder;

public class WorldBorderS2CPacket implements Packet {
    private class_2582 field_11652;
    private int portalTeleportPosLimit;
    private double centerX;
    private double centerZ;
    private double size;
    private double oldSize;
    private long interpolationDuration;
    private int warningTime;
    private int warningBlocks;

    public WorldBorderS2CPacket() {
    }

    public WorldBorderS2CPacket(WorldBorder var1, class_2582 var2) {
        this.field_11652 = var2;
        this.centerX = var1.getCenterX();
        this.centerZ = var1.getCenterZ();
        this.oldSize = var1.getOldSize();
        this.size = var1.getTargetSize();
        this.interpolationDuration = var1.getInterpolationDuration();
        this.portalTeleportPosLimit = var1.getMaxWorldBorderRadius();
        this.warningBlocks = var1.getWarningBlocks();
        this.warningTime = var1.getWarningTime();
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.field_11652 = (class_2582)var1.readEnumConstant(class_2582.class);
        switch (this.field_11652) {
            case SET_SIZE:
                this.size = var1.readDouble();
                break;
            case LERP_SIZE:
                this.oldSize = var1.readDouble();
                this.size = var1.readDouble();
                this.interpolationDuration = var1.readVarLong();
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
                this.oldSize = var1.readDouble();
                this.size = var1.readDouble();
                this.interpolationDuration = var1.readVarLong();
                this.portalTeleportPosLimit = var1.readVarInt();
                this.warningBlocks = var1.readVarInt();
                this.warningTime = var1.readVarInt();
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeEnum(this.field_11652);
        switch (this.field_11652) {
            case SET_SIZE:
                var1.writeDouble(this.size);
                break;
            case LERP_SIZE:
                var1.writeDouble(this.oldSize);
                var1.writeDouble(this.size);
                var1.writeVarLong(this.interpolationDuration);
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
                var1.writeDouble(this.oldSize);
                var1.writeDouble(this.size);
                var1.writeVarLong(this.interpolationDuration);
                var1.writeVarInt(this.portalTeleportPosLimit);
                var1.writeVarInt(this.warningBlocks);
                var1.writeVarInt(this.warningTime);
        }
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onWorldBorder(this);
    }

    @Environment(EnvType.CLIENT)
    public void apply(WorldBorder var1) {
        switch (this.field_11652) {
            case SET_SIZE:
                var1.setSize(this.size);
                break;
            case LERP_SIZE:
                var1.interpolateSize(this.oldSize, this.size, this.interpolationDuration);
                break;
            case SET_CENTER:
                var1.setCenter(this.centerX, this.centerZ);
                break;
            case SET_WARNING_BLOCKS:
                var1.setWarningBlocks(this.warningBlocks);
                break;
            case SET_WARNING_TIME:
                var1.setWarningTime(this.warningTime);
                break;
            case INITIALIZE:
                var1.setCenter(this.centerX, this.centerZ);
                if (this.interpolationDuration > 0L) {
                    var1.interpolateSize(this.oldSize, this.size, this.interpolationDuration);
                } else {
                    var1.setSize(this.size);
                }

                var1.setMaxWorldBorderRadius(this.portalTeleportPosLimit);
                var1.setWarningBlocks(this.warningBlocks);
                var1.setWarningTime(this.warningTime);
        }
    }
}

