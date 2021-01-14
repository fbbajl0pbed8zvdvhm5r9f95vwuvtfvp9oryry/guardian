package net.minecraft.network.protocol.game;

import it.unimi.dsi.fastutil.shorts.ShortSet;
import java.io.IOException;
import java.util.function.BiConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;

public class ClientboundSectionBlocksUpdatePacket implements Packet<ClientGamePacketListener> {
    private SectionPos sectionPos;
    private short[] positions;
    private BlockState[] states;
    private boolean suppressLightUpdates;

    public ClientboundSectionBlocksUpdatePacket() {
    }

    public ClientboundSectionBlocksUpdatePacket(
        SectionPos sectionPos, ShortSet changedBlocks, LevelChunkSection levelChunkSection, boolean suppressLightUpdates
    ) {
        this.sectionPos = sectionPos;
        this.suppressLightUpdates = suppressLightUpdates;
        this.initFields(changedBlocks.size());
        int i = 0;

        for (short s : changedBlocks) {
            this.positions[i] = s;
            this.states[i] = levelChunkSection.getBlockState(SectionPos.sectionRelativeX(s), SectionPos.sectionRelativeY(s), SectionPos.sectionRelativeZ(s));
            i++;
        }
    }

    private void initFields(int i) {
        this.positions = new short[i];
        this.states = new BlockState[i];
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.sectionPos = SectionPos.of(friendlyByteBuf.readLong());
        this.suppressLightUpdates = friendlyByteBuf.readBoolean();
        int i = friendlyByteBuf.readVarInt();
        this.initFields(i);

        for (int j = 0; j < this.positions.length; j++) {
            long l = friendlyByteBuf.readVarLong();
            this.positions[j] = (short)(l & 4095L);
            this.states[j] = Block.BLOCK_STATE_REGISTRY.byId((int)(l >>> 12));
        }
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeLong(this.sectionPos.asLong());
        buffer.writeBoolean(this.suppressLightUpdates);
        buffer.writeVarInt(this.positions.length);

        for (int i = 0; i < this.positions.length; i++) {
            buffer.writeVarLong(Block.getId(this.states[i]) << 12 | this.positions[i]);
        }
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleChunkBlocksUpdate(this);
    }

    public void runUpdates(BiConsumer<BlockPos, BlockState> consumer) {
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        for (int i = 0; i < this.positions.length; i++) {
            short s = this.positions[i];
            mutableBlockPos.set(this.sectionPos.relativeToBlockX(s), this.sectionPos.relativeToBlockY(s), this.sectionPos.relativeToBlockZ(s));
            consumer.accept(mutableBlockPos, this.states[i]);
        }
    }

    @Environment(EnvType.CLIENT)
    public boolean shouldSuppressLightUpdates() {
        return this.suppressLightUpdates;
    }
}

