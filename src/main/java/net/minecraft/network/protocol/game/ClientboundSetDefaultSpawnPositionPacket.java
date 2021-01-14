package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ClientboundSetDefaultSpawnPositionPacket implements Packet<ClientGamePacketListener> {
    private BlockPos pos;
    private float angle;

    public ClientboundSetDefaultSpawnPositionPacket() {
    }

    public ClientboundSetDefaultSpawnPositionPacket(BlockPos pos, float angle) {
        this.pos = pos;
        this.angle = angle;
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.pos = friendlyByteBuf.readBlockPos();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeBlockPos(this.pos);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleSetSpawn(this);
    }

    @Environment(EnvType.CLIENT)
    public BlockPos getPos() {
        return this.pos;
    }

    @Environment(EnvType.CLIENT)
    public float getAngle() {
        return this.angle;
    }
}

