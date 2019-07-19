package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ClientboundSetChunkCacheRadiusPacket implements Packet<ClientGamePacketListener> {
    private int radius;

    public ClientboundSetChunkCacheRadiusPacket() {
    }

    public ClientboundSetChunkCacheRadiusPacket(int i) {
        this.radius = i;
    }

    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.radius = friendlyByteBuf.readVarInt();
    }

    public void write(FriendlyByteBuf friendlyByteBuf) throws IOException {
        friendlyByteBuf.writeVarInt(this.radius);
    }

    public void handle(ClientGamePacketListener clientGamePacketListener) {
        clientGamePacketListener.handleSetChunkCacheRadius(this);
    }

    @Environment(EnvType.CLIENT)
    public int getRadius() {
        return this.radius;
    }
}

