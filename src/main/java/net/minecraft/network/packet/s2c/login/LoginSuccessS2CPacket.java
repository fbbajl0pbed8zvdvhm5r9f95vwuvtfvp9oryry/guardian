package net.minecraft.network.packet.s2c.login;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.network.handler.ClientLoginPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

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
        this.profile = new GameProfile(var2, var3);
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(this.profile.getId());
        var1.writeString(this.profile.getName());
    }

    public void handle(ClientLoginPacketHandler var1) {
        var1.handleLoginSuccess(this);
    }

    @Override
    public boolean canBeHandledOffMainThread() {
        return true;
    }
}

