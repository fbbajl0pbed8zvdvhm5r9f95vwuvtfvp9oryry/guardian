package net.minecraft.network.protocol.game;

import com.google.common.collect.Lists;
import java.util.BitSet;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.SectionPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.lighting.LevelLightEngine;

public class ClientboundLightUpdatePacketData {
    private final BitSet skyYMask;
    private final BitSet blockYMask;
    private final BitSet emptySkyYMask;
    private final BitSet emptyBlockYMask;
    private final List<byte[]> skyUpdates;
    private final List<byte[]> blockUpdates;
    private final boolean trustEdges;

    public ClientboundLightUpdatePacketData(
        ChunkPos chunkPos, LevelLightEngine levelLightEngine, @Nullable BitSet skyLight, @Nullable BitSet blockLight, boolean trustEdges
    ) {
        this.trustEdges = trustEdges;
        this.skyYMask = new BitSet();
        this.blockYMask = new BitSet();
        this.emptySkyYMask = new BitSet();
        this.emptyBlockYMask = new BitSet();
        this.skyUpdates = Lists.newArrayList();
        this.blockUpdates = Lists.newArrayList();

        for (int i = 0; i < levelLightEngine.getLightSectionCount(); i++) {
            if (skyLight == null || skyLight.get(i)) {
                this.prepareSectionData(chunkPos, levelLightEngine, LightLayer.SKY, i, this.skyYMask, this.emptySkyYMask, this.skyUpdates);
            }

            if (blockLight == null || blockLight.get(i)) {
                this.prepareSectionData(chunkPos, levelLightEngine, LightLayer.BLOCK, i, this.blockYMask, this.emptyBlockYMask, this.blockUpdates);
            }
        }
    }

    public ClientboundLightUpdatePacketData(FriendlyByteBuf buffer, int i, int j) {
        this.trustEdges = buffer.readBoolean();
        this.skyYMask = buffer.readBitSet();
        this.blockYMask = buffer.readBitSet();
        this.emptySkyYMask = buffer.readBitSet();
        this.emptyBlockYMask = buffer.readBitSet();
        this.skyUpdates = buffer.readList(friendlyByteBuf -> friendlyByteBuf.readByteArray(2048));
        this.blockUpdates = buffer.readList(friendlyByteBuf -> friendlyByteBuf.readByteArray(2048));
    }

    public void write(FriendlyByteBuf buffer) {
        buffer.writeBoolean(this.trustEdges);
        buffer.writeBitSet(this.skyYMask);
        buffer.writeBitSet(this.blockYMask);
        buffer.writeBitSet(this.emptySkyYMask);
        buffer.writeBitSet(this.emptyBlockYMask);
        buffer.writeCollection(this.skyUpdates, FriendlyByteBuf::writeByteArray);
        buffer.writeCollection(this.blockUpdates, FriendlyByteBuf::writeByteArray);
    }

    private void prepareSectionData(
        ChunkPos chunkPos, LevelLightEngine levelLightEngine, LightLayer lightLayer, int i, BitSet skyLight, BitSet blockLight, List<byte[]> list
    ) {
        DataLayer dataLayer = levelLightEngine.getLayerListener(lightLayer)
            .getDataLayerData(SectionPos.of(chunkPos, levelLightEngine.getMinLightSection() + i));
        if (dataLayer != null) {
            if (dataLayer.isEmpty()) {
                blockLight.set(i);
            } else {
                skyLight.set(i);
                list.add((byte[])dataLayer.getData().clone());
            }
        }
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

