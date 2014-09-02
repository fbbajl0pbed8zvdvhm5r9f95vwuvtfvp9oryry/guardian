package net.minecraft.network.packet.s2c.play;

import net.minecraft.util.PacketByteBuf;

public class class_2028 extends EntityS2CPacket {
    public class_2028() {
    }

    public class_2028(int var1, byte var2, byte var3, byte var4, boolean var5) {
        super(var1);
        this.x = var2;
        this.y = var3;
        this.z = var4;
        this.onGround = var5;
    }

    @Override
    public void read(PacketByteBuf var1) {
        super.read(var1);
        this.x = var1.readByte();
        this.y = var1.readByte();
        this.z = var1.readByte();
        this.onGround = var1.readBoolean();
    }

    @Override
    public void write(PacketByteBuf var1) {
        super.write(var1);
        var1.writeByte(this.x);
        var1.writeByte(this.y);
        var1.writeByte(this.z);
        var1.writeBoolean(this.onGround);
    }
}

