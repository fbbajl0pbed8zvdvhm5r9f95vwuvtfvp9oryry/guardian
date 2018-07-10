package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class NbtQueryS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int id;
    @Nullable
    private NbtCompound nbt;

    public NbtQueryS2CPacket() {
    }

    public NbtQueryS2CPacket(int i, @Nullable NbtCompound nbtCompound) {
        this.id = i;
        this.nbt = nbtCompound;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.id = packetByteBuf.readVarInt();
        this.nbt = packetByteBuf.readNbtCompound();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.id);
        packetByteBuf.writeNbtCompound(this.nbt);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleNbtQuery(this);
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public NbtCompound getNbt() {
        return this.nbt;
    }

    @Override
    public boolean canBeSkipped() {
        return true;
    }
}

