package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;

public class EntityMovePacket__Angles extends EntityMovePacket {
    public EntityMovePacket__Angles() {
        this.hasAngles = true;
    }

    public EntityMovePacket__Angles(int var1, byte var2, byte var3) {
        super(var1);
        this.yaw = var2;
        this.pitch = var3;
        this.hasAngles = true;
    }

    @Override
    public void read(DataInputStream var1) {
        super.read(var1);
        this.yaw = var1.readByte();
        this.pitch = var1.readByte();
    }

    @Override
    public void write(DataOutputStream var1) {
        super.write(var1);
        var1.writeByte(this.yaw);
        var1.writeByte(this.pitch);
    }

    @Override
    public int getSize() {
        return 6;
    }
}

