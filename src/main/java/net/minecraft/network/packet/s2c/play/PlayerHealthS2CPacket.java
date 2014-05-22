package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class PlayerHealthS2CPacket implements Packet {
    private float health;
    private int hunger;
    private float saturation;

    public PlayerHealthS2CPacket() {
    }

    public PlayerHealthS2CPacket(float var1, int var2, float var3) {
        this.health = var1;
        this.hunger = var2;
        this.saturation = var3;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.health = var1.readFloat();
        this.hunger = var1.readVarInt();
        this.saturation = var1.readFloat();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeFloat(this.health);
        var1.writeVarInt(this.hunger);
        var1.writeFloat(this.saturation);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handlePlayerHealth(this);
    }

    @Environment(EnvType.CLIENT)
    public float getHealth() {
        return this.health;
    }

    @Environment(EnvType.CLIENT)
    public int getHunger() {
        return this.hunger;
    }

    @Environment(EnvType.CLIENT)
    public float getSaturation() {
        return this.saturation;
    }
}

