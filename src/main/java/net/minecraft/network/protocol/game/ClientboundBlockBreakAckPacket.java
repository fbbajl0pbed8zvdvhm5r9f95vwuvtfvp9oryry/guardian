package net.minecraft.network.protocol.game;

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
    private final BlockPos pos;
    private final BlockState state;
    private final ServerboundPlayerActionPacket.Action action;
    private final boolean allGood;

    public ClientboundBlockBreakAckPacket(BlockPos pos, BlockState state, ServerboundPlayerActionPacket.Action action, boolean allGood, String reason) {
        this.pos = pos.immutable();
        this.state = state;
        this.action = action;
        this.allGood = allGood;
    }

    public ClientboundBlockBreakAckPacket(FriendlyByteBuf buffer) {
        this.pos = buffer.readBlockPos();
        this.state = Block.BLOCK_STATE_REGISTRY.byId(buffer.readVarInt());
        this.action = buffer.readEnum(ServerboundPlayerActionPacket.Action.class);
        this.allGood = buffer.readBoolean();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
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

    public BlockState getState() {
        return this.state;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public boolean allGood() {
        return this.allGood;
    }

    public ServerboundPlayerActionPacket.Action action() {
        return this.action;
    }
}

