package net.minecraft.network.packet.s2c.play;

import com.google.common.collect.Lists;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.io.IOException;
import java.util.List;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtLongArray;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.WorldChunkSection;

public class WorldChunkS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int chunkX;
    private int chunkZ;
    private int sections;
    private NbtCompound f_40641193;
    private byte[] data;
    private List<NbtCompound> blockEntities;
    private boolean full;

    public WorldChunkS2CPacket() {
    }

    public WorldChunkS2CPacket(WorldChunk worldChunk, int i) {
        ChunkPos chunkPos = worldChunk.getPos();
        this.chunkX = chunkPos.x;
        this.chunkZ = chunkPos.z;
        this.full = i == 65535;
        this.f_40641193 = new NbtCompound();

        for (Entry<HeightMap.Type, HeightMap> entry : worldChunk.getHeightMapTypes()) {
            if (entry.getKey().m_06313047()) {
                this.f_40641193.put(entry.getKey().getId(), new NbtLongArray(entry.getValue().getRawData()));
            }
        }

        this.data = new byte[this.findBufferSize(worldChunk, i)];
        this.sections = this.writeChunkData(new PacketByteBuf(this.getWriteBuffer()), worldChunk, i);
        this.blockEntities = Lists.newArrayList();

        for (Entry<BlockPos, BlockEntity> entry2 : worldChunk.getBlockEntities().entrySet()) {
            BlockPos blockPos = entry2.getKey();
            BlockEntity blockEntity = entry2.getValue();
            int j = blockPos.getY() >> 4;
            if (this.isFull() || (i & 1 << j) != 0) {
                NbtCompound nbtCompound = blockEntity.toNbt();
                this.blockEntities.add(nbtCompound);
            }
        }
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.chunkX = packetByteBuf.readInt();
        this.chunkZ = packetByteBuf.readInt();
        this.full = packetByteBuf.readBoolean();
        this.sections = packetByteBuf.readVarInt();
        this.f_40641193 = packetByteBuf.readNbtCompound();
        int i = packetByteBuf.readVarInt();
        if (i > 2097152) {
            throw new RuntimeException("Chunk Packet trying to allocate too much memory on read.");
        }

        this.data = new byte[i];
        packetByteBuf.readBytes(this.data);
        int j = packetByteBuf.readVarInt();
        this.blockEntities = Lists.newArrayList();

        for (int k = 0; k < j; k++) {
            this.blockEntities.add(packetByteBuf.readNbtCompound());
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeInt(this.chunkX);
        packetByteBuf.writeInt(this.chunkZ);
        packetByteBuf.writeBoolean(this.full);
        packetByteBuf.writeVarInt(this.sections);
        packetByteBuf.writeNbtCompound(this.f_40641193);
        packetByteBuf.writeVarInt(this.data.length);
        packetByteBuf.writeBytes(this.data);
        packetByteBuf.writeVarInt(this.blockEntities.size());

        for (NbtCompound nbtCompound : this.blockEntities) {
            packetByteBuf.writeNbtCompound(nbtCompound);
        }
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleWorldChunk(this);
    }

    @Environment(EnvType.CLIENT)
    public PacketByteBuf getReadBuffer() {
        return new PacketByteBuf(Unpooled.wrappedBuffer(this.data));
    }

    private ByteBuf getWriteBuffer() {
        ByteBuf byteBuf = Unpooled.wrappedBuffer(this.data);
        byteBuf.writerIndex(0);
        return byteBuf;
    }

    public int writeChunkData(PacketByteBuf packetByteBuf, WorldChunk worldChunk, int i) {
        int j = 0;
        WorldChunkSection[] worldChunkSections = worldChunk.getSections();
        int k = 0;

        for (int l = worldChunkSections.length; k < l; k++) {
            WorldChunkSection worldChunkSection = worldChunkSections[k];
            if (worldChunkSection != WorldChunk.EMPTY && (!this.isFull() || !worldChunkSection.isEmpty()) && (i & 1 << k) != 0) {
                j |= 1 << k;
                worldChunkSection.m_66170254(packetByteBuf);
            }
        }

        if (this.isFull()) {
            Biome[] biomes = worldChunk.getBiomes();

            for (int m = 0; m < biomes.length; m++) {
                packetByteBuf.writeInt(Registry.BIOME.getId(biomes[m]));
            }
        }

        return j;
    }

    protected int findBufferSize(WorldChunk worldChunk, int i) {
        int j = 0;
        WorldChunkSection[] worldChunkSections = worldChunk.getSections();
        int k = 0;

        for (int l = worldChunkSections.length; k < l; k++) {
            WorldChunkSection worldChunkSection = worldChunkSections[k];
            if (worldChunkSection != WorldChunk.EMPTY && (!this.isFull() || !worldChunkSection.isEmpty()) && (i & 1 << k) != 0) {
                j += worldChunkSection.m_41053491();
            }
        }

        if (this.isFull()) {
            j += worldChunk.getBiomes().length * 4;
        }

        return j;
    }

    public boolean isFull() {
        return this.full;
    }

    @Environment(EnvType.CLIENT)
    public int getChunkZ() {
        return this.chunkX;
    }

    @Environment(EnvType.CLIENT)
    public int getChunkX() {
        return this.chunkZ;
    }

    @Environment(EnvType.CLIENT)
    public int getSections() {
        return this.sections;
    }

    @Environment(EnvType.CLIENT)
    public NbtCompound m_21247459() {
        return this.f_40641193;
    }

    @Environment(EnvType.CLIENT)
    public List<NbtCompound> getBlockEntities() {
        return this.blockEntities;
    }
}

