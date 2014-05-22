package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class PlayerXpS2CPacket implements Packet {
    private float levelProgress;
    private int xp;
    private int level;

    public PlayerXpS2CPacket() {
    }

    public PlayerXpS2CPacket(float var1, int var2, int var3) {
        this.levelProgress = var1;
        this.xp = var2;
        this.level = var3;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.levelProgress = var1.readFloat();
        this.level = var1.readVarInt();
        this.xp = var1.readVarInt();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeFloat(this.levelProgress);
        var1.writeVarInt(this.level);
        var1.writeVarInt(this.xp);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handlePlayerXp(this);
    }

    @Environment(EnvType.CLIENT)
    public float getLevelProgress() {
        return this.levelProgress;
    }

    @Environment(EnvType.CLIENT)
    public int getXp() {
        return this.xp;
    }

    @Environment(EnvType.CLIENT)
    public int getLevel() {
        return this.level;
    }
}

