package net.minecraft.network.packet.s2c.login;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1983;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientLoginPacketListener;
import net.minecraft.text.Text;
import net.minecraft.util.PacketByteBuf;

public class LoginDisconnectS2CPacket extends Packet {
    private Text reason;

    public LoginDisconnectS2CPacket() {
    }

    public LoginDisconnectS2CPacket(Text var1) {
        this.reason = var1;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.reason = class_1983.method_7479(var1.readString(32767));
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.method_7423(class_1983.method_7476(this.reason));
    }

    public void apply(ClientLoginPacketListener var1) {
        var1.onDisconnect(this);
    }

    @Override
    public boolean method_7533() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    public Text getReason() {
        return this.reason;
    }
}

