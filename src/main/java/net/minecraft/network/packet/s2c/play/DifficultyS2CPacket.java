package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;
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

    public void apply(ClientPlayPacketListener var1) {
        var1.onDifficulty(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.difficulty = Difficulty.byOrdinal(var1.readUnsignedByte());
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.difficulty.getId());
    }

    @Environment(EnvType.CLIENT)
    public boolean isDifficultyLocked() {
        return this.locked;
    }

    @Environment(EnvType.CLIENT)
    public Difficulty getDifficulty() {
        return this.difficulty;
    }
}

