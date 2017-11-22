package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.BlockPos;

public class WorldEventS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int event;
    private BlockPos pos;
    private int data;
    private boolean global;

    public WorldEventS2CPacket() {
    }

    public WorldEventS2CPacket(int i, BlockPos blockPos, int j, boolean bl) {
        this.event = i;
        this.pos = blockPos.immutable();
        this.data = j;
        this.global = bl;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.event = packetByteBuf.readInt();
        this.pos = packetByteBuf.readBlockPos();
        this.data = packetByteBuf.readInt();
        this.global = packetByteBuf.readBoolean();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeInt(this.event);
        packetByteBuf.writeBlockPos(this.pos);
        packetByteBuf.writeInt(this.data);
        packetByteBuf.writeBoolean(this.global);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleWorldEvent(this);
    }

    @Environment(EnvType.CLIENT)
    public boolean isGlobal() {
        return this.global;
    }

    @Environment(EnvType.CLIENT)
    public int getEvent() {
        return this.event;
    }

    @Environment(EnvType.CLIENT)
    public int getData() {
        return this.data;
    }

    @Environment(EnvType.CLIENT)
    public BlockPos getPos() {
        return this.pos;
    }
}

