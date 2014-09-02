package net.minecraft.network.packet.c2s.login;

import com.mojang.authlib.GameProfile;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerLoginPacketListener;
import net.minecraft.util.PacketByteBuf;

public class LoginHelloC2SPacket implements Packet {
    private GameProfile profile;

    public LoginHelloC2SPacket() {
    }

    public LoginHelloC2SPacket(GameProfile var1) {
        this.profile = var1;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.profile = new GameProfile(null, var1.readString(16));
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(this.profile.getName());
    }

    public void apply(ServerLoginPacketListener var1) {
        var1.onHello(this);
    }

    public GameProfile getProfile() {
        return this.profile;
    }
}

