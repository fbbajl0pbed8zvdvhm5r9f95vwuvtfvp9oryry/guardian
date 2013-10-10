package net.minecraft.network.packet.s2c.play;

import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class PlayerHealthS2CPacket extends Packet {
    public float health;
    public int hunger;
    public float saturation;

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
        this.hunger = var1.readShort();
        this.saturation = var1.readFloat();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeFloat(this.health);
        var1.writeShort(this.hunger);
        var1.writeFloat(this.saturation);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handlePlayerHealth(this);
    }
}

