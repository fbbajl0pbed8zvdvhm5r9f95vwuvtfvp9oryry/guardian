package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.level.block.Block;

/**
 * Triggers a block event on the client.
 * 
 * @see Block#triggerEvent
 * @see Level#blockEvent
 */
public class ClientboundBlockEventPacket implements Packet<ClientGamePacketListener> {
    private BlockPos pos;
    private int b0;
    private int b1;
    private Block block;

    public ClientboundBlockEventPacket() {
    }

    /**
     * @param b0 first parameter of the block event. The meaning of this value depends on the block.
     * @param b1 second parameter of the block event. The meaning of this value depends on the block.
     */
    public ClientboundBlockEventPacket(BlockPos pos, Block block, int b0, int b1) {
        this.pos = pos;
        this.block = block;
        this.b0 = b0;
        this.b1 = b1;
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.pos = friendlyByteBuf.readBlockPos();
        this.b0 = friendlyByteBuf.readUnsignedByte();
        this.b1 = friendlyByteBuf.readUnsignedByte();
        this.block = Registry.BLOCK.byId(friendlyByteBuf.readVarInt());
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeBlockPos(this.pos);
        buffer.writeByte(this.b0);
        buffer.writeByte(this.b1);
        buffer.writeVarInt(Registry.BLOCK.getId(this.block));
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleBlockEvent(this);
    }

    @Environment(EnvType.CLIENT)
    public BlockPos getPos() {
        return this.pos;
    }

    /**
     * First parameter of the block event. The meaning of this value depends on the block.
     */
    @Environment(EnvType.CLIENT)
    public int getB0() {
        return this.b0;
    }

    /**
     * Second parameter of the block event. The meaning of this value depends on the block.
     */
    @Environment(EnvType.CLIENT)
    public int getB1() {
        return this.b1;
    }

    @Environment(EnvType.CLIENT)
    public Block getBlock() {
        return this.block;
    }
}

