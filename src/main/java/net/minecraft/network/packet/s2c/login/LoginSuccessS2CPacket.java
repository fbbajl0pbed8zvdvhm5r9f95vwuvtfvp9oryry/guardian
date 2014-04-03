package net.minecraft.network.packet.s2c.login;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientLoginPacketListener;
import net.minecraft.util.PacketByteBuf;

public class LoginSuccessS2CPacket extends Packet {
    private GameProfile profile;

    public LoginSuccessS2CPacket() {
    }

    public LoginSuccessS2CPacket(GameProfile var1) {
        this.profile = var1;
    }

    @Override
    public void read(PacketByteBuf var1) {
        String var2 = var1.readString(36);
        String var3 = var1.readString(16);
        UUID var4 = UUID.fromString(var2);
        this.profile = new GameProfile(var4, var3);
    }

    @Override
    public void write(PacketByteBuf var1) {
        UUID var2 = this.profile.getId();
        var1.method_7423(var2 == null ? "" : var2.toString());
        var1.method_7423(this.profile.getName());
    }

    public void apply(ClientLoginPacketListener var1) {
        var1.onLoginSuccess(this);
    }

    @Override
    public boolean method_7533() {
        return true;
    }
}

