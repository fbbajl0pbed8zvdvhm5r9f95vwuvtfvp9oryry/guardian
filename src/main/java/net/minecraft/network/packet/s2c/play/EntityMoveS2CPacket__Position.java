package net.minecraft.network.packet.s2c.play;

import net.minecraft.network.PacketByteBuf;

public class EntityMoveS2CPacket__Position extends EntityMoveS2CPacket {
    public EntityMoveS2CPacket__Position() {
    }

    public EntityMoveS2CPacket__Position(int var1, byte var2, byte var3, byte var4) {
        super(var1);
        this.dx = var2;
        this.dy = var3;
        this.dz = var4;
    }

    @Override
    public void read(PacketByteBuf var1) {
        super.read(var1);
        this.dx = var1.readByte();
        this.dy = var1.readByte();
        this.dz = var1.readByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        super.write(var1);
        var1.writeByte(this.dx);
        var1.writeByte(this.dy);
        var1.writeByte(this.dz);
    }

    @Override
    public String asString() {
        return super.asString() + String.format(", xa=%d, ya=%d, za=%d", this.dx, this.dy, this.dz);
    }
}

