package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class GameEventS2CPacket implements Packet {
    public static final String[] EVENT_MESSAGES = new String[]{"tile.bed.notValid", null, null, "gameMode.changed"};
    private int event;
    private float data;

    public GameEventS2CPacket() {
    }

    public GameEventS2CPacket(int var1, float var2) {
        this.event = var1;
        this.data = var2;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.event = var1.readUnsignedByte();
        this.data = var1.readFloat();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.event);
        var1.writeFloat(this.data);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleGameEvent(this);
    }

    @Environment(EnvType.CLIENT)
    public int getEvent() {
        return this.event;
    }

    @Environment(EnvType.CLIENT)
    public float getData() {
        return this.data;
    }
}

