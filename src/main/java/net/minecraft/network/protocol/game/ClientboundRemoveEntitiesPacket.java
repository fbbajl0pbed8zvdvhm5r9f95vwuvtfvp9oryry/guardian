package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ClientboundRemoveEntitiesPacket implements Packet<ClientGamePacketListener> {
    private int[] entityIds;

    public ClientboundRemoveEntitiesPacket() {
    }

    public ClientboundRemoveEntitiesPacket(int... is) {
        this.entityIds = is;
    }

    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.entityIds = new int[friendlyByteBuf.readVarInt()];

        for(int i = 0; i < this.entityIds.length; ++i) {
            this.entityIds[i] = friendlyByteBuf.readVarInt();
        }

    }

    public void write(FriendlyByteBuf friendlyByteBuf) throws IOException {
        friendlyByteBuf.writeVarInt(this.entityIds.length);
        int[] var2 = this.entityIds;
        int var3 = var2.length;

        for(int var4 = 0; var4 < var3; ++var4) {
            int i = var2[var4];
            friendlyByteBuf.writeVarInt(i);
        }

    }

    public void handle(ClientGamePacketListener clientGamePacketListener) {
        clientGamePacketListener.handleRemoveEntity(this);
    }

    @Environment(EnvType.CLIENT)
    public int[] getEntityIds() {
        return this.entityIds;
    }
}

