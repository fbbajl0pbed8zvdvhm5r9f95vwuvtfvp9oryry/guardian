package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class ExperienceBarUpdateS2CPacket implements Packet {
    private float health;
    private int food;
    private int xpLevel;

    public ExperienceBarUpdateS2CPacket() {
    }

    public ExperienceBarUpdateS2CPacket(float var1, int var2, int var3) {
        this.health = var1;
        this.food = var2;
        this.xpLevel = var3;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.health = var1.readFloat();
        this.xpLevel = var1.readVarInt();
        this.food = var1.readVarInt();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeFloat(this.health);
        var1.writeVarInt(this.xpLevel);
        var1.writeVarInt(this.food);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onExperienceBarUpdate(this);
    }

    @Environment(EnvType.CLIENT)
    public float getBarProgress() {
        return this.health;
    }

    @Environment(EnvType.CLIENT)
    public int getExperienceLevel() {
        return this.food;
    }

    @Environment(EnvType.CLIENT)
    public int getExperience() {
        return this.xpLevel;
    }
}

