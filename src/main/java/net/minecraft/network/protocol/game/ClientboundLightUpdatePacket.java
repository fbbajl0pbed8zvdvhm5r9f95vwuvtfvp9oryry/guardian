package net.minecraft.network.protocol.game;

import com.google.common.collect.Lists;
import java.util.BitSet;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.SectionPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.lighting.LevelLightEngine;

public class ClientboundLightUpdatePacket implements Packet<ClientGamePacketListener> {
    private final int x;
    private final int z;
    private final BitSet skyYMask;
    private final BitSet blockYMask;
    private final BitSet emptySkyYMask;
    private final BitSet emptyBlockYMask;
    private final List<byte[]> skyUpdates;
    private final List<byte[]> blockUpdates;
    private final boolean trustEdges;

    public ClientboundLightUpdatePacket(
        ChunkPos chunkPos, LevelLightEngine lightEngine, @Nullable BitSet changedSkySections, @Nullable BitSet changedBlockSections, boolean trustEdges
    ) {
        this.x = chunkPos.x;
        this.z = chunkPos.z;
        this.trustEdges = trustEdges;
        this.skyYMask = new BitSet();
        this.blockYMask = new BitSet();
        this.emptySkyYMask = new BitSet();
        this.emptyBlockYMask = new BitSet();
        this.skyUpdates = Lists.newArrayList();
        this.blockUpdates = Lists.newArrayList();

        for (int i = 0; i < lightEngine.getLightSectionCount(); i++) {
            if (changedSkySections == null || changedSkySections.get(i)) {
                prepareSectionData(chunkPos, lightEngine, LightLayer.SKY, i, this.skyYMask, this.emptySkyYMask, this.skyUpdates);
            }

            if (changedBlockSections == null || changedBlockSections.get(i)) {
                prepareSectionData(chunkPos, lightEngine, LightLayer.BLOCK, i, this.blockYMask, this.emptyBlockYMask, this.blockUpdates);
            }
        }
    }

    private static void prepareSectionData(
        ChunkPos chunkPos, LevelLightEngine lightEngine, LightLayer lightLayer, int sectionIndex, BitSet yMask, BitSet emptyYMask, List<byte[]> updateData
    ) {
        DataLayer dataLayer = lightEngine.getLayerListener(lightLayer)
            .getDataLayerData(SectionPos.of(chunkPos, lightEngine.getMinLightSection() + sectionIndex));
        if (dataLayer != null) {
            if (dataLayer.isEmpty()) {
                emptyYMask.set(sectionIndex);
            } else {
                yMask.set(sectionIndex);
                updateData.add((byte[])dataLayer.getData().clone());
            }
        }
    }

    public ClientboundLightUpdatePacket(FriendlyByteBuf buffer) {
        this.x = buffer.readVarInt();
        this.z = buffer.readVarInt();
        this.trustEdges = buffer.readBoolean();
        this.skyYMask = buffer.readBitSet();
        this.blockYMask = buffer.readBitSet();
        this.emptySkyYMask = buffer.readBitSet();
        this.emptyBlockYMask = buffer.readBitSet();
        this.skyUpdates = buffer.readList(friendlyByteBuf -> friendlyByteBuf.readByteArray(2048));
        this.blockUpdates = buffer.readList(friendlyByteBuf -> friendlyByteBuf.readByteArray(2048));
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.x);
        buffer.writeVarInt(this.z);
        buffer.writeBoolean(this.trustEdges);
        buffer.writeBitSet(this.skyYMask);
        buffer.writeBitSet(this.blockYMask);
        buffer.writeBitSet(this.emptySkyYMask);
        buffer.writeBitSet(this.emptyBlockYMask);
        buffer.writeCollection(this.skyUpdates, FriendlyByteBuf::writeByteArray);
        buffer.writeCollection(this.blockUpdates, FriendlyByteBuf::writeByteArray);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleLightUpdatePacked(this);
    }

    public int getX() {
        return this.x;
    }

    public int getZ() {
        return this.z;
    }

    public BitSet getSkyYMask() {
        return this.skyYMask;
    }

    public BitSet getEmptySkyYMask() {
        return this.emptySkyYMask;
    }

    public List<byte[]> getSkyUpdates() {
        return this.skyUpdates;
    }

    public BitSet getBlockYMask() {
        return this.blockYMask;
    }

    public BitSet getEmptyBlockYMask() {
        return this.emptyBlockYMask;
    }

    public List<byte[]> getBlockUpdates() {
        return this.blockUpdates;
    }

    public boolean getTrustEdges() {
        return this.trustEdges;
    }
}

