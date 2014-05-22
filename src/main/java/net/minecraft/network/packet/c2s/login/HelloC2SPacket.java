package net.minecraft.network.packet.c2s.login;

import com.mojang.authlib.GameProfile;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerLoginPacketHandler;

public class HelloC2SPacket implements Packet {
    private GameProfile profile;

    public HelloC2SPacket() {
    }

    public HelloC2SPacket(GameProfile var1) {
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

    public void handle(ServerLoginPacketHandler var1) {
        var1.handleHello(this);
    }

    public GameProfile getProfile() {
        return this.profile;
    }
}

