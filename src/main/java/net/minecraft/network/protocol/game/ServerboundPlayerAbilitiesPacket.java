package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.player.Abilities;

public class ServerboundPlayerAbilitiesPacket implements Packet<ServerGamePacketListener> {
    private boolean isFlying;

    public ServerboundPlayerAbilitiesPacket() {
    }

    public ServerboundPlayerAbilitiesPacket(Abilities abilities) {
        this.isFlying = abilities.flying;
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        byte b = friendlyByteBuf.readByte();
        this.isFlying = (b & 2) != 0;
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        byte b = 0;
        if (this.isFlying) {
            b = (byte)(b | 2);
        }

        buffer.writeByte(b);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ServerGamePacketListener handler) {
        handler.handlePlayerAbilities(this);
    }

    public boolean isFlying() {
        return this.isFlying;
    }
}

