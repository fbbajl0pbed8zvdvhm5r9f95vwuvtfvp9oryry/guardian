package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.PacketHandler;

public class RemoveEntitiesPacket extends Packet {
    public int[] ids;

    public RemoveEntitiesPacket() {
    }

    public RemoveEntitiesPacket(int... var1) {
        this.ids = var1;
    }

    @Override
    public void read(DataInputStream var1) {
        this.ids = new int[var1.readByte()];

        for (int var2 = 0; var2 < this.ids.length; var2++) {
            this.ids[var2] = var1.readInt();
        }
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeByte(this.ids.length);

        for (int var2 = 0; var2 < this.ids.length; var2++) {
            var1.writeInt(this.ids[var2]);
        }
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleRemoveEntities(this);
    }

    @Override
    public int getSize() {
        return 1 + this.ids.length * 4;
    }
}

