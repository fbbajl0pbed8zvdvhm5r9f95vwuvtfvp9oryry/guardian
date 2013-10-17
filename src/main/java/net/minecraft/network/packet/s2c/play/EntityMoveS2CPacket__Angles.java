package net.minecraft.network.packet.s2c.play;

import net.minecraft.network.PacketByteBuf;

public class EntityMoveS2CPacket__Angles extends EntityMoveS2CPacket {
    public EntityMoveS2CPacket__Angles() {
        this.hasAngles = true;
    }

    public EntityMoveS2CPacket__Angles(int var1, byte var2, byte var3) {
        super(var1);
        this.yaw = var2;
        this.pitch = var3;
        this.hasAngles = true;
    }

    @Override
    public void read(PacketByteBuf var1) {
        super.read(var1);
        this.yaw = var1.readByte();
        this.pitch = var1.readByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        super.write(var1);
        var1.writeByte(this.yaw);
        var1.writeByte(this.pitch);
    }

    @Override
    public String asString() {
        return super.asString() + String.format(", yRot=%d, xRot=%d", this.yaw, this.pitch);
    }
}

