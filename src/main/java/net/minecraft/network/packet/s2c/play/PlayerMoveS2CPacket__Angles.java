package net.minecraft.network.packet.s2c.play;

import net.minecraft.network.PacketByteBuf;

public class PlayerMoveS2CPacket__Angles extends PlayerMoveS2CPacket {
    public PlayerMoveS2CPacket__Angles() {
        this.hasAngles = true;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.yaw = var1.readFloat();
        this.pitch = var1.readFloat();
        super.read(var1);
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeFloat(this.yaw);
        var1.writeFloat(this.pitch);
        super.write(var1);
    }
}

