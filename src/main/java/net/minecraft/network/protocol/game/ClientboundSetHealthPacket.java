package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ClientboundSetHealthPacket implements Packet<ClientGamePacketListener> {
    private float health;
    private int food;
    private float saturation;

    public ClientboundSetHealthPacket() {
    }

    public ClientboundSetHealthPacket(float health, int food, float saturation) {
        this.health = health;
        this.food = food;
        this.saturation = saturation;
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.health = friendlyByteBuf.readFloat();
        this.food = friendlyByteBuf.readVarInt();
        this.saturation = friendlyByteBuf.readFloat();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeFloat(this.health);
        buffer.writeVarInt(this.food);
        buffer.writeFloat(this.saturation);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleSetHealth(this);
    }

    @Environment(EnvType.CLIENT)
    public float getHealth() {
        return this.health;
    }

    @Environment(EnvType.CLIENT)
    public int getFood() {
        return this.food;
    }

    @Environment(EnvType.CLIENT)
    public float getSaturation() {
        return this.saturation;
    }
}

