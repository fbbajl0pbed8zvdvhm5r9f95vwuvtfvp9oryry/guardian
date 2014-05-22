package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.scoreboard.ScoreboardObjective;

public class ScoreboardDisplayS2CPacket implements Packet {
    private int slot;
    private String objective;

    public ScoreboardDisplayS2CPacket() {
    }

    public ScoreboardDisplayS2CPacket(int var1, ScoreboardObjective var2) {
        this.slot = var1;
        if (var2 == null) {
            this.objective = "";
        } else {
            this.objective = var2.getName();
        }
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.slot = var1.readByte();
        this.objective = var1.readString(16);
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.slot);
        var1.writeString(this.objective);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleScoreboardDisplay(this);
    }

    @Environment(EnvType.CLIENT)
    public int getSlot() {
        return this.slot;
    }

    @Environment(EnvType.CLIENT)
    public String getObjective() {
        return this.objective;
    }
}

