package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class RemoveEntitiesS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int[] ids;

    public RemoveEntitiesS2CPacket() {
    }

    public RemoveEntitiesS2CPacket(int... is) {
        this.ids = is;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.ids = new int[packetByteBuf.readVarInt()];

        for (int i = 0; i < this.ids.length; i++) {
            this.ids[i] = packetByteBuf.readVarInt();
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.ids.length);

        for (int i = 0; i < this.ids.length; i++) {
            packetByteBuf.writeVarInt(this.ids[i]);
        }
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleRemoveEntities(this);
    }

    @Environment(EnvType.CLIENT)
    public int[] getIds() {
        return this.ids;
    }
}

