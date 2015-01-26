package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class PlayerHealthS2CPacket implements Packet<ClientPlayPacketHandler> {
    private float health;
    private int hunger;
    private float saturation;

    public PlayerHealthS2CPacket() {
    }

    public PlayerHealthS2CPacket(float f, int i, float g) {
        this.health = f;
        this.hunger = i;
        this.saturation = g;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.health = packetByteBuf.readFloat();
        this.hunger = packetByteBuf.readVarInt();
        this.saturation = packetByteBuf.readFloat();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeFloat(this.health);
        packetByteBuf.writeVarInt(this.hunger);
        packetByteBuf.writeFloat(this.saturation);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handlePlayerHealth(this);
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

