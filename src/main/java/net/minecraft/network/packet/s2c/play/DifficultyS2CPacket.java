package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.Difficulty;

public class DifficultyS2CPacket implements Packet {
    private Difficulty difficulty;
    private boolean locked;

    public DifficultyS2CPacket() {
    }

    public DifficultyS2CPacket(Difficulty var1, boolean var2) {
        this.difficulty = var1;
        this.locked = var2;
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleDifficulty(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.difficulty = Difficulty.byId(var1.readUnsignedByte());
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.difficulty.getId());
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

