package net.minecraft.network.packet.s2c.play;

import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.text.Text;
import net.minecraft.text.Text__Serializer;

public class DisconnectS2CPacket extends Packet {
    public Text reason;

    public DisconnectS2CPacket() {
    }

    public DisconnectS2CPacket(Text var1) {
        this.reason = var1;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.reason = Text__Serializer.fromJson(var1.readString(32767));
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(Text__Serializer.toJson(this.reason));
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleDisconnect(this);
    }

    @Override
    public boolean canBeHandledOffMainThread() {
        return true;
    }
}

