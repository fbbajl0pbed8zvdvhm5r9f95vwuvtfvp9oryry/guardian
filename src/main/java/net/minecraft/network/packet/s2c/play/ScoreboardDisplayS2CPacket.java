package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.util.PacketByteBuf;

public class ScoreboardDisplayS2CPacket implements Packet {
    private int slot;
    private String name;

    public ScoreboardDisplayS2CPacket() {
    }

    public ScoreboardDisplayS2CPacket(int var1, ScoreboardObjective var2) {
        this.slot = var1;
        if (var2 == null) {
            this.name = "";
        } else {
            this.name = var2.getName();
        }
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.slot = var1.readByte();
        this.name = var1.readString(16);
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.slot);
        var1.writeString(this.name);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onScoreboardDisplay(this);
    }

    @Environment(EnvType.CLIENT)
    public int getSlot() {
        return this.slot;
    }

    @Environment(EnvType.CLIENT)
    public String getName() {
        return this.name;
    }
}

