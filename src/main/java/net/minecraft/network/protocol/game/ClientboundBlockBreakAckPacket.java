package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ClientboundBlockBreakAckPacket implements Packet<ClientGamePacketListener> {
    /**
     * Unused (probably related to the unused parameter in the constructor)
     */
    private static final Logger LOGGER = LogManager.getLogger();
    private BlockPos pos;
    private BlockState state;
    ServerboundPlayerActionPacket.Action action;
    private boolean allGood;

    public ClientboundBlockBreakAckPacket() {
    }

    public ClientboundBlockBreakAckPacket(BlockPos pos, BlockState state, ServerboundPlayerActionPacket.Action action, boolean allGood, String reason) {
        this.pos = pos.immutable();
        this.state = state;
        this.action = action;
        this.allGood = allGood;
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.pos = friendlyByteBuf.readBlockPos();
        this.state = Block.BLOCK_STATE_REGISTRY.byId(friendlyByteBuf.readVarInt());
        this.action = friendlyByteBuf.readEnum(ServerboundPlayerActionPacket.Action.class);
        this.allGood = friendlyByteBuf.readBoolean();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeBlockPos(this.pos);
        buffer.writeVarInt(Block.getId(this.state));
        buffer.writeEnum(this.action);
        buffer.writeBoolean(this.allGood);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleBlockBreakAck(this);
    }

    @Environment(EnvType.CLIENT)
    public BlockState getState() {
        return this.state;
    }

    @Environment(EnvType.CLIENT)
    public BlockPos getPos() {
        return this.pos;
    }

    @Environment(EnvType.CLIENT)
    public boolean allGood() {
        return this.allGood;
    }

    @Environment(EnvType.CLIENT)
    public ServerboundPlayerActionPacket.Action action() {
        return this.action;
    }
}

