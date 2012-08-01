package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;

public class EntityMovePacket__Position extends EntityMovePacket {
    public EntityMovePacket__Position() {
    }

    public EntityMovePacket__Position(int var1, byte var2, byte var3, byte var4) {
        super(var1);
        this.dx = var2;
        this.dy = var3;
        this.dz = var4;
    }

    @Override
    public void read(DataInputStream var1) {
        super.read(var1);
        this.dx = var1.readByte();
        this.dy = var1.readByte();
        this.dz = var1.readByte();
    }

    @Override
    public void write(DataOutputStream var1) {
        super.write(var1);
        var1.writeByte(this.dx);
        var1.writeByte(this.dy);
        var1.writeByte(this.dz);
    }

    @Override
    public int getSize() {
        return 7;
    }
}

