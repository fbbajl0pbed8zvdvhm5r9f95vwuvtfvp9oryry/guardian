package net.minecraft.network.protocol.game;

import com.google.common.collect.Lists;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.BitSet;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.ChunkBiomeContainer;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;

public class ClientboundLevelChunkPacket implements Packet<ClientGamePacketListener> {
    public static final int TWO_MEGABYTES = 2097152;
    private final int x;
    private final int z;
    private final BitSet availableSections;
    private final CompoundTag heightmaps;
    private final int[] biomes;
    private final byte[] buffer;
    private final List<CompoundTag> blockEntitiesTags;

    public ClientboundLevelChunkPacket(LevelChunk chunk) {
        ChunkPos chunkPos = chunk.getPos();
        this.x = chunkPos.x;
        this.z = chunkPos.z;
        this.heightmaps = new CompoundTag();

        for (Entry<Heightmap.Types, Heightmap> entry : chunk.getHeightmaps()) {
            if (entry.getKey().sendToClient()) {
                this.heightmaps.put(entry.getKey().getSerializationKey(), new LongArrayTag(entry.getValue().getRawData()));
            }
        }

        this.biomes = chunk.getBiomes().writeBiomes();
        this.buffer = new byte[this.calculateChunkSize(chunk)];
        this.availableSections = this.extractChunkData(new FriendlyByteBuf(this.getWriteBuffer()), chunk);
        this.blockEntitiesTags = Lists.newArrayList();

        for (Entry<BlockPos, BlockEntity> entry2 : chunk.getBlockEntities().entrySet()) {
            BlockEntity blockEntity = entry2.getValue();
            CompoundTag compoundTag = blockEntity.getUpdateTag();
            this.blockEntitiesTags.add(compoundTag);
        }
    }

    public ClientboundLevelChunkPacket(FriendlyByteBuf buffer) {
        this.x = buffer.readInt();
        this.z = buffer.readInt();
        this.availableSections = buffer.readBitSet();
        this.heightmaps = buffer.readNbt();
        if (this.heightmaps == null) {
            throw new RuntimeException("Can't read heightmap in packet for [" + this.x + ", " + this.z + "]");
        }

        this.biomes = buffer.readVarIntArray(ChunkBiomeContainer.MAX_SIZE);
        int i = buffer.readVarInt();
        if (i > 2097152) {
            throw new RuntimeException("Chunk Packet trying to allocate too much memory on read.");
        }

        this.buffer = new byte[i];
        buffer.readBytes(this.buffer);
        this.blockEntitiesTags = buffer.readList(FriendlyByteBuf::readNbt);
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeInt(this.x);
        buffer.writeInt(this.z);
        buffer.writeBitSet(this.availableSections);
        buffer.writeNbt(this.heightmaps);
        buffer.writeVarIntArray(this.biomes);
        buffer.writeVarInt(this.buffer.length);
        buffer.writeBytes(this.buffer);
        buffer.writeCollection(this.blockEntitiesTags, FriendlyByteBuf::writeNbt);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleLevelChunk(this);
    }

    public FriendlyByteBuf getReadBuffer() {
        return new FriendlyByteBuf(Unpooled.wrappedBuffer(this.buffer));
    }

    private ByteBuf getWriteBuffer() {
        ByteBuf byteBuf = Unpooled.wrappedBuffer(this.buffer);
        byteBuf.writerIndex(0);
        return byteBuf;
    }

    public BitSet extractChunkData(FriendlyByteBuf buffer, LevelChunk chunk) {
        BitSet bitSet = new BitSet();
        LevelChunkSection[] levelChunkSections = chunk.getSections();
        int i = 0;

        for (int j = levelChunkSections.length; i < j; i++) {
            LevelChunkSection levelChunkSection = levelChunkSections[i];
            if (levelChunkSection != LevelChunk.EMPTY_SECTION && !levelChunkSection.isEmpty()) {
                bitSet.set(i);
                levelChunkSection.write(buffer);
            }
        }

        return bitSet;
    }

    protected int calculateChunkSize(LevelChunk chunk) {
        int i = 0;
        LevelChunkSection[] levelChunkSections = chunk.getSections();
        int j = 0;

        for (int k = levelChunkSections.length; j < k; j++) {
            LevelChunkSection levelChunkSection = levelChunkSections[j];
            if (levelChunkSection != LevelChunk.EMPTY_SECTION && !levelChunkSection.isEmpty()) {
                i += levelChunkSection.getSerializedSize();
            }
        }

        return i;
    }

    public int getX() {
        return this.x;
    }

    public int getZ() {
        return this.z;
    }

    public BitSet getAvailableSections() {
        return this.availableSections;
    }

    public CompoundTag getHeightmaps() {
        return this.heightmaps;
    }

    public List<CompoundTag> getBlockEntitiesTags() {
        return this.blockEntitiesTags;
    }

    public int[] getBiomes() {
        return this.biomes;
    }
}

