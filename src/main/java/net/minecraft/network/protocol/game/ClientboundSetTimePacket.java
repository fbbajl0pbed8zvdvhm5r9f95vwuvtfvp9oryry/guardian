package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ClientboundSetTimePacket implements Packet<ClientGamePacketListener> {
    private long gameTime;
    private long dayTime;

    public ClientboundSetTimePacket() {
    }

    public ClientboundSetTimePacket(long gameTime, long dayTime, boolean daylightCycleEnabled) {
        this.gameTime = gameTime;
        this.dayTime = dayTime;
        if (!daylightCycleEnabled) {
            this.dayTime = -this.dayTime;
            if (this.dayTime == 0L) {
                this.dayTime = -1L;
            }
        }
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.gameTime = friendlyByteBuf.readLong();
        this.dayTime = friendlyByteBuf.readLong();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeLong(this.gameTime);
        buffer.writeLong(this.dayTime);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleSetTime(this);
    }

    @Environment(EnvType.CLIENT)
    public long getGameTime() {
        return this.gameTime;
    }

    @Environment(EnvType.CLIENT)
    public long getDayTime() {
        return this.dayTime;
    }
}

