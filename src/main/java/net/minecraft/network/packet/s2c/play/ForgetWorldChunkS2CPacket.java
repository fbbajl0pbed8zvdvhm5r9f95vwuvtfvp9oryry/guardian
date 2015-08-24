package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.chunk.WorldChunk;

public class ForgetWorldChunkS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int chunkX;
    private int chunkZ;

    public ForgetWorldChunkS2CPacket() {
    }

    public ForgetWorldChunkS2CPacket(WorldChunk worldChunk) {
        this.chunkX = worldChunk.chunkX;
        this.chunkZ = worldChunk.chunkZ;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.chunkX = packetByteBuf.readInt();
        this.chunkZ = packetByteBuf.readInt();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeInt(this.chunkX);
        packetByteBuf.writeInt(this.chunkZ);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleForgetWorldChunk(this);
    }

    @Environment(EnvType.CLIENT)
    public int getChunkX() {
        return this.chunkX;
    }

    @Environment(EnvType.CLIENT)
    public int getChunkZ() {
        return this.chunkZ;
    }
}

