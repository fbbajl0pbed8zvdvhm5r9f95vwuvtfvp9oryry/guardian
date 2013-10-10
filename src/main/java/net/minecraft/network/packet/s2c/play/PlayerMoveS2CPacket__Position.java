package net.minecraft.network.packet.s2c.play;

import net.minecraft.network.PacketByteBuf;

public class PlayerMoveS2CPacket__Position extends PlayerMoveS2CPacket {
    public PlayerMoveS2CPacket__Position() {
        this.hasPos = true;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.x = var1.readDouble();
        this.minY = var1.readDouble();
        this.y = var1.readDouble();
        this.z = var1.readDouble();
        super.read(var1);
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeDouble(this.x);
        var1.writeDouble(this.minY);
        var1.writeDouble(this.y);
        var1.writeDouble(this.z);
        super.write(var1);
    }
}

