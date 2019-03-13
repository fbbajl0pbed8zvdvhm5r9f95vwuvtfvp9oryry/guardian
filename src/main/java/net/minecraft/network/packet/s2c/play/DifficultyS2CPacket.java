package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.Difficulty;

public class DifficultyS2CPacket implements Packet<ClientPlayPacketHandler> {
    private Difficulty difficulty;
    private boolean locked;

    public DifficultyS2CPacket() {
    }

    public DifficultyS2CPacket(Difficulty difficulty, boolean bl) {
        this.difficulty = difficulty;
        this.locked = bl;
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleDifficulty(this);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.difficulty = Difficulty.byId(packetByteBuf.readUnsignedByte());
        this.locked = packetByteBuf.readBoolean();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeByte(this.difficulty.getId());
        packetByteBuf.writeBoolean(this.locked);
    }

    @Environment(EnvType.CLIENT)
    public boolean getLocked() {
        return this.locked;
    }

    @Environment(EnvType.CLIENT)
    public Difficulty getDifficulty() {
        return this.difficulty;
    }
}

