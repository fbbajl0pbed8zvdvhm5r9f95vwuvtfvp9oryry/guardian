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
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.WorldChunkSection;

public class WorldChunkS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int chunkX;
    private int chunkZ;
    private int sections;
    private byte[] data;
    private List<NbtCompound> blockEntities;
    private boolean full;

    public WorldChunkS2CPacket() {
    }

    public WorldChunkS2CPacket(WorldChunk worldChunk, int i) {
        this.chunkX = worldChunk.chunkX;
        this.chunkZ = worldChunk.chunkZ;
        this.full = i == 65535;
        boolean bl = worldChunk.getWorld().dimension.hasSkyLight();
        this.data = new byte[this.findBufferSize(worldChunk, bl, i)];
        this.sections = this.writeChunkData(new PacketByteBuf(this.getWriteBuffer()), worldChunk, bl, i);
        this.blockEntities = Lists.newArrayList();

        for (Entry<BlockPos, BlockEntity> entry : worldChunk.getBlockEntities().entrySet()) {
            BlockPos blockPos = entry.getKey();
            BlockEntity blockEntity = entry.getValue();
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

    public int writeChunkData(PacketByteBuf packetByteBuf, WorldChunk worldChunk, boolean bl, int i) {
        int j = 0;
        WorldChunkSection[] worldChunkSections = worldChunk.getSections();
        int k = 0;

        for (int l = worldChunkSections.length; k < l; k++) {
            WorldChunkSection worldChunkSection = worldChunkSections[k];
            if (worldChunkSection != WorldChunk.EMPTY && (!this.isFull() || !worldChunkSection.isEmpty()) && (i & 1 << k) != 0) {
                j |= 1 << k;
                worldChunkSection.getBlockStateStorage().write(packetByteBuf);
                packetByteBuf.writeBytes(worldChunkSection.getBlockLightStorage().getData());
                if (bl) {
                    packetByteBuf.writeBytes(worldChunkSection.getSkyLightStorage().getData());
                }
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

    protected int findBufferSize(WorldChunk worldChunk, boolean bl, int i) {
        int j = 0;
        WorldChunkSection[] worldChunkSections = worldChunk.getSections();
        int k = 0;

        for (int l = worldChunkSections.length; k < l; k++) {
            WorldChunkSection worldChunkSection = worldChunkSections[k];
            if (worldChunkSection != WorldChunk.EMPTY && (!this.isFull() || !worldChunkSection.isEmpty()) && (i & 1 << k) != 0) {
                j += worldChunkSection.getBlockStateStorage().getSerializedSize();
                j += worldChunkSection.getBlockLightStorage().getData().length;
                if (bl) {
                    j += worldChunkSection.getSkyLightStorage().getData().length;
                }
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
    public List<NbtCompound> getBlockEntities() {
        return this.blockEntities;
    }
}

