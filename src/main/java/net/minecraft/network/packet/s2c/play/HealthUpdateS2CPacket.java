package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class HealthUpdateS2CPacket implements Packet {
    private float barProgress;
    private int xpLevel;
    private float saturation;

    public HealthUpdateS2CPacket() {
    }

    public HealthUpdateS2CPacket(float var1, int var2, float var3) {
        this.barProgress = var1;
        this.xpLevel = var2;
        this.saturation = var3;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.barProgress = var1.readFloat();
        this.xpLevel = var1.readVarInt();
        this.saturation = var1.readFloat();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeFloat(this.barProgress);
        var1.writeVarInt(this.xpLevel);
        var1.writeFloat(this.saturation);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onHealthUpdate(this);
    }

    @Environment(EnvType.CLIENT)
    public float getHealth() {
        return this.barProgress;
    }

    @Environment(EnvType.CLIENT)
    public int getFood() {
        return this.xpLevel;
    }

    @Environment(EnvType.CLIENT)
    public float getSaturation() {
        return this.saturation;
    }
}

