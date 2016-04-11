package net.minecraft.world.chunk;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.BitStorage;
import net.minecraft.util.math.MathHelper;

public class PalettedContainer implements PaletteResizer {
    private static final Palette GLOBAL_PALETTE = new GlobalPalette();
    protected static final BlockState DEFAULT_STATE = Blocks.AIR.defaultState();
    protected BitStorage storage;
    protected Palette palette;
    private int bits = 0;

    public PalettedContainer() {
        this.setBits(4);
    }

    private static int getIndex(int i, int j, int k) {
        return j << 8 | k << 4 | i;
    }

    private void setBits(int i) {
        if (i != this.bits) {
            this.bits = i;
            if (this.bits <= 4) {
                this.bits = 4;
                this.palette = new LinearPalette(this.bits, this);
            } else if (this.bits <= 8) {
                this.palette = new HashMapPalette(this.bits, this);
            } else {
                this.palette = GLOBAL_PALETTE;
                this.bits = MathHelper.log2DeBruijn(Block.STATE_REGISTRY.size());
            }

            this.palette.idFor(DEFAULT_STATE);
            this.storage = new BitStorage(this.bits, 4096);
        }
    }

    @Override
    public int resize(int i, BlockState blockState) {
        BitStorage bitStorage = this.storage;
        Palette palette = this.palette;
        this.setBits(i);

        for (int j = 0; j < bitStorage.getSize(); j++) {
            BlockState blockState2 = palette.valueFor(bitStorage.get(j));
            if (blockState2 != null) {
                this.set(j, blockState2);
            }
        }

        return this.palette.idFor(blockState);
    }

    public void set(int i, int j, int k, BlockState blockState) {
        this.set(getIndex(i, j, k), blockState);
    }

    protected void set(int i, BlockState blockState) {
        int j = this.palette.idFor(blockState);
        this.storage.set(i, j);
    }

    public BlockState get(int i, int j, int k) {
        return this.get(getIndex(i, j, k));
    }

    protected BlockState get(int i) {
        BlockState blockState = this.palette.valueFor(this.storage.get(i));
        return blockState == null ? DEFAULT_STATE : blockState;
    }

    @Environment(EnvType.CLIENT)
    public void read(PacketByteBuf packetByteBuf) {
        int i = packetByteBuf.readByte();
        if (this.bits != i) {
            this.setBits(i);
        }

        this.palette.read(packetByteBuf);
        packetByteBuf.readLongArray(this.storage.getRaw());
    }

    public void write(PacketByteBuf packetByteBuf) {
        packetByteBuf.writeByte(this.bits);
        this.palette.write(packetByteBuf);
        packetByteBuf.writeLongArray(this.storage.getRaw());
    }

    @Nullable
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

    public void read(byte[] bs, ChunkNibbleStorage chunkNibbleStorage, @Nullable ChunkNibbleStorage chunkNibbleStorage2) {
        for (int i = 0; i < 4096; i++) {
            int j = i & 15;
            int k = i >> 8 & 15;
            int l = i >> 4 & 15;
            int m = chunkNibbleStorage2 == null ? 0 : chunkNibbleStorage2.get(j, k, l);
            int n = m << 12 | (bs[i] & 255) << 4 | chunkNibbleStorage.get(j, k, l);
            this.set(i, Block.STATE_REGISTRY.get(n));
        }
    }

    public int getSerializedSize() {
        return 1 + this.palette.getSerializedSize() + PacketByteBuf.getVarIntSizeBytes(this.storage.getSize()) + this.storage.getRaw().length * 8;
    }
}

