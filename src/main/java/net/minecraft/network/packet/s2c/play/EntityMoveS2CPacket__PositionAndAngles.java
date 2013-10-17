package net.minecraft.network.packet.s2c.play;

import net.minecraft.network.PacketByteBuf;

public class EntityMoveS2CPacket__PositionAndAngles extends EntityMoveS2CPacket {
    public EntityMoveS2CPacket__PositionAndAngles() {
        this.hasAngles = true;
    }

    public EntityMoveS2CPacket__PositionAndAngles(int var1, byte var2, byte var3, byte var4, byte var5, byte var6) {
        super(var1);
        this.dx = var2;
        this.dy = var3;
        this.dz = var4;
        this.yaw = var5;
        this.pitch = var6;
        this.hasAngles = true;
    }

    @Override
    public void read(PacketByteBuf var1) {
        super.read(var1);
        this.dx = var1.readByte();
        this.dy = var1.readByte();
        this.dz = var1.readByte();
        this.yaw = var1.readByte();
        this.pitch = var1.readByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        super.write(var1);
        var1.writeByte(this.dx);
        var1.writeByte(this.dy);
        var1.writeByte(this.dz);
        var1.writeByte(this.yaw);
        var1.writeByte(this.pitch);
    }

    @Override
    public String asString() {
        return super.asString() + String.format(", xa=%d, ya=%d, za=%d, yRot=%d, xRot=%d", this.dx, this.dy, this.dz, this.yaw, this.pitch);
    }
}

