package net.minecraft.network.packet.s2c.login;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientLoginPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.text.Text;
import net.minecraft.text.Text__Serializer;

public class LoginFailS2CPacket extends Packet {
    private Text reason;

    public LoginFailS2CPacket() {
    }

    public LoginFailS2CPacket(Text var1) {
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

    public void handle(ClientLoginPacketHandler var1) {
        var1.handleLoginFail(this);
    }

    @Override
    public boolean canBeHandledOffMainThread() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    public Text getReason() {
        return this.reason;
    }
}

