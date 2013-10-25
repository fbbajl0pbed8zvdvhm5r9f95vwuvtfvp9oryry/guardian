package net.minecraft.network.packet.s2c.play;

import net.minecraft.util.PacketByteBuf;

public class class_2029 extends EntityS2CPacket {
    public class_2029() {
        this.rotate = true;
    }

    public class_2029(int var1, byte var2, byte var3, byte var4, byte var5, byte var6) {
        super(var1);
        this.x = var2;
        this.y = var3;
        this.z = var4;
        this.yaw = var5;
        this.pitch = var6;
        this.rotate = true;
    }

    @Override
    public void read(PacketByteBuf var1) {
        super.read(var1);
        this.x = var1.readByte();
        this.y = var1.readByte();
        this.z = var1.readByte();
        this.yaw = var1.readByte();
        this.pitch = var1.readByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        super.write(var1);
        var1.writeByte(this.x);
        var1.writeByte(this.y);
        var1.writeByte(this.z);
        var1.writeByte(this.yaw);
        var1.writeByte(this.pitch);
    }

    @Override
    public String dataToString() {
        return super.dataToString() + String.format(", xa=%d, ya=%d, za=%d, yRot=%d, xRot=%d", this.x, this.y, this.z, this.yaw, this.pitch);
    }
}

