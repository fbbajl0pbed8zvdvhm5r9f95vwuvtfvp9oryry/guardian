package net.minecraft.network.protocol.game;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public record ClientboundBlockBreakAckPacket(BlockPos pos, BlockState state, ServerboundPlayerActionPacket.Action action, boolean allGood)
    implements Packet<ClientGamePacketListener> {
    /**
     * Unused (probably related to the unused parameter in the constructor)
     */
    private static final Logger LOGGER = LogManager.getLogger();

    public ClientboundBlockBreakAckPacket(BlockPos pos, BlockState state, ServerboundPlayerActionPacket.Action action, boolean allGood, String reason) {
        this(pos, state, action, allGood);
    }

    public ClientboundBlockBreakAckPacket {
        pos = pos.immutable();
    }

    public ClientboundBlockBreakAckPacket(FriendlyByteBuf buffer) {
        this(
            buffer.readBlockPos(),
            Block.BLOCK_STATE_REGISTRY.byId(buffer.readVarInt()),
            buffer.readEnum(ServerboundPlayerActionPacket.Action.class),
            buffer.readBoolean()
        );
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
}

