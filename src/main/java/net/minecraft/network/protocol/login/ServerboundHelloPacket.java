package net.minecraft.network.protocol.login;

import com.mojang.authlib.GameProfile;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ServerboundHelloPacket implements Packet<ServerLoginPacketListener> {
    private final GameProfile gameProfile;

    public ServerboundHelloPacket(GameProfile gameProfile) {
        this.gameProfile = gameProfile;
    }

    public ServerboundHelloPacket(FriendlyByteBuf buffer) {
        this.gameProfile = new GameProfile(null, buffer.readUtf(16));
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeUtf(this.gameProfile.getName());
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ServerLoginPacketListener handler) {
        handler.handleHello(this);
    }

    public GameProfile getGameProfile() {
        return this.gameProfile;
    }
}

