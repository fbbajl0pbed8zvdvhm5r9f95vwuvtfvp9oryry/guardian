package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class DestroyEntityS2CPacket extends Packet {
    public int[] entityIds;

    public DestroyEntityS2CPacket() {
    }

    public DestroyEntityS2CPacket(int... var1) {
        this.entityIds = var1;
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.entityIds = new int[var1.readByte()];

        for (int var2 = 0; var2 < this.entityIds.length; var2++) {
            this.entityIds[var2] = var1.readInt();
        }
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeByte(this.entityIds.length);

        for (int var2 = 0; var2 < this.entityIds.length; var2++) {
            var1.writeInt(this.entityIds[var2]);
        }
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onEntitiesDestroy(this);
    }

    @Override
    public int getSize() {
        return 1 + this.entityIds.length * 4;
    }
}

