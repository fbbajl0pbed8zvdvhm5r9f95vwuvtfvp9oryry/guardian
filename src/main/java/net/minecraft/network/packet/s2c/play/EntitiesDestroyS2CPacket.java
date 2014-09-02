package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class EntitiesDestroyS2CPacket implements Packet {
    private int[] entityIds;

    public EntitiesDestroyS2CPacket() {
    }

    public EntitiesDestroyS2CPacket(int... var1) {
        this.entityIds = var1;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.entityIds = new int[var1.readVarInt()];

        for (int var2 = 0; var2 < this.entityIds.length; var2++) {
            this.entityIds[var2] = var1.readVarInt();
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.entityIds.length);

        for (int var2 = 0; var2 < this.entityIds.length; var2++) {
            var1.writeVarInt(this.entityIds[var2]);
        }
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onEntitiesDestroy(this);
    }

    @Environment(EnvType.CLIENT)
    public int[] getEntityIds() {
        return this.entityIds;
    }
}

