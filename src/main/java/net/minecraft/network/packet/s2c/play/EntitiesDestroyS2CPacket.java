package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class EntitiesDestroyS2CPacket extends Packet {
    private int[] entityIds;

    public EntitiesDestroyS2CPacket() {
    }

    public EntitiesDestroyS2CPacket(int... var1) {
        this.entityIds = var1;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.entityIds = new int[var1.readByte()];

        for (int var2 = 0; var2 < this.entityIds.length; var2++) {
            this.entityIds[var2] = var1.readInt();
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.entityIds.length);

        for (int var2 = 0; var2 < this.entityIds.length; var2++) {
            var1.writeInt(this.entityIds[var2]);
        }
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onEntitiesDestroy(this);
    }

    @Override
    public String dataToString() {
        StringBuilder var1 = new StringBuilder();

        for (int var2 = 0; var2 < this.entityIds.length; var2++) {
            if (var2 > 0) {
                var1.append(", ");
            }

            var1.append(this.entityIds[var2]);
        }

        return String.format("entities=%d[%s]", this.entityIds.length, var1);
    }

    @Environment(EnvType.CLIENT)
    public int[] getEntityIds() {
        return this.entityIds;
    }
}

