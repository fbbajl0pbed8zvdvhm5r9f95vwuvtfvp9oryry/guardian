package net.minecraft.world.chunk;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.BitStorage;
import net.minecraft.util.math.MathHelper;

public class PalettedContainer implements HashMapPalette.PaletteResizer {
    private BitStorage storage;
    private HashMapPalette palette = new HashMapPalette(this);

    @Override
    public PalettedContainer resize(int i) {
        BitStorage bitStorage = this.storage;
        int j = MathHelper.log2DeBruijn(i);
        this.storage = new BitStorage(j, 4096);

        for (int k = 0; k < 4096; k++) {
            this.storage.set(k, bitStorage.get(k));
        }

        return this;
    }

    public PalettedContainer() {
        this.storage = new BitStorage(4, 4096);
    }

    private static int getIndex(int i, int j, int k) {
        return j << 8 | k << 4 | i;
    }

    public void set(int i, int j, int k, BlockState blockState) {
        this.set(getIndex(i, j, k), blockState);
    }

    private void set(int i, BlockState blockState) {
        int j = this.palette.valueFor(blockState);
        this.storage.set(i, j);
    }

    public BlockState get(int i, int j, int k) {
        return this.get(getIndex(i, j, k));
    }

    private BlockState get(int i) {
        return this.palette.idFor(this.storage.get(i));
    }

    public void write(PacketByteBuf packetByteBuf) {
        this.palette.write(packetByteBuf);
        packetByteBuf.writeVarInt(this.storage.m_28105373());
        packetByteBuf.writeLongArray(this.storage.getRaw());
    }

    @Environment(EnvType.CLIENT)
    public void read(PacketByteBuf packetByteBuf) {
        this.palette.read(packetByteBuf);
        int i = packetByteBuf.readVarInt();
        if (i != this.storage.m_28105373()) {
            this.storage = new BitStorage(i, this.storage.getSize());
        }

        packetByteBuf.readLongArray(this.storage.getRaw());
    }

    public ChunkNibbleStorage write(byte[] bs, ChunkNibbleStorage chunkNibbleStorage) {
        ChunkNibbleStorage chunkNibbleStorage2 = null;

        for (int i = 0; i < 4096; i++) {
            int j = Block.STATE_REGISTRY.getId(this.get(i));
            int k = i & 15;
            int l = i >> 8 & 15;
            int m = i >> 4 & 15;
            if ((j >> 12 & 15) != 0) {
                if (chunkNibbleStorage2 == null) {
                    chunkNibbleStorage2 = new ChunkNibbleStorage();
                }

                chunkNibbleStorage2.set(k, l, m, j >> 12 & 15);
            }

            bs[i] = (byte)(j >> 4 & 0xFF);
            chunkNibbleStorage.set(k, l, m, j & 15);
        }

        return chunkNibbleStorage2;
    }

    public void read(byte[] bs, ChunkNibbleStorage chunkNibbleStorage, ChunkNibbleStorage chunkNibbleStorage2) {
        for (int i = 0; i < 4096; i++) {
            int j = i & 15;
            int k = i >> 8 & 15;
            int l = i >> 4 & 15;
            int m = chunkNibbleStorage2 == null ? 0 : chunkNibbleStorage2.get(j, k, l);
            int n = m << 12 | (bs[i] & 255) << 4 | chunkNibbleStorage.get(j, k, l);
            this.set(i, Block.STATE_REGISTRY.get(n));
        }
    }
}

