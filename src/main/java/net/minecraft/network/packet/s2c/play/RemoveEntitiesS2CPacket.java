package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class RemoveEntitiesS2CPacket extends Packet {
    private int[] ids;

    public RemoveEntitiesS2CPacket() {
    }

    public RemoveEntitiesS2CPacket(int... var1) {
        this.ids = var1;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.ids = new int[var1.readVarInt()];

        for (int var2 = 0; var2 < this.ids.length; var2++) {
            this.ids[var2] = var1.readVarInt();
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.ids.length);

        for (int var2 = 0; var2 < this.ids.length; var2++) {
            var1.writeVarInt(this.ids[var2]);
        }
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleRemoveEntities(this);
    }

    @Override
    public String asString() {
        StringBuilder var1 = new StringBuilder();

        for (int var2 = 0; var2 < this.ids.length; var2++) {
            if (var2 > 0) {
                var1.append(", ");
            }

            var1.append(this.ids[var2]);
        }

        return String.format("entities=%d[%s]", this.ids.length, var1);
    }

    @Environment(EnvType.CLIENT)
    public int[] getIds() {
        return this.ids;
    }
}

