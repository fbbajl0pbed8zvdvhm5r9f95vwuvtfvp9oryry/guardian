package net.minecraft.world.chunk;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.BitStorage;
import net.minecraft.util.math.MathHelper;

public class PalettedContainer implements PaletteResizer {
    private static final Palette GLOBAL_PALETTE = new GlobalPalette();
    protected static final BlockState DEFAULT_STATE = Blocks.AIR.defaultState();
    private static final PaletteResizer dummyPaletteResize = new PaletteResizer() {
        @Override
        public int resize(int i, BlockState blockState) {
            return 0;
        }
    };
    protected BitStorage storage;
    protected Palette palette;
    private int bits;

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
            } else if (this.bits < 9) {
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

    public void read(NbtCompound nbtCompound) {
        NbtList nbtList = nbtCompound.getList("Palette", 10);
        int i = Math.max(4, MathHelper.log2DeBruijn(nbtList.size()));
        if (i != this.bits) {
            this.setBits(i);
        }

        this.palette.read(nbtList);
        long[] ls = nbtCompound.getLongArray("BlockStates");
        int j = ls.length * 64 / 4096;
        if (this.palette == GLOBAL_PALETTE) {
            Palette palette = new HashMapPalette(i, dummyPaletteResize);
            palette.read(nbtList);
            BitStorage bitStorage = new BitStorage(i, 4096, ls);

            for (int k = 0; k < 4096; k++) {
                this.storage.set(k, GLOBAL_PALETTE.idFor(palette.valueFor(bitStorage.get(k))));
            }
        } else if (j == this.bits) {
            System.arraycopy(ls, 0, this.storage.getRaw(), 0, ls.length);
        } else {
            BitStorage bitStorage2 = new BitStorage(j, 4096, ls);

            for (int l = 0; l < 4096; l++) {
                this.storage.set(l, bitStorage2.get(l));
            }
        }
    }

    public void write(NbtCompound nbtCompound) {
        HashMapPalette hashMapPalette = new HashMapPalette(this.bits, dummyPaletteResize);
        hashMapPalette.idFor(Blocks.AIR.defaultState());
        int[] is = new int[4096];

        for (int i = 0; i < 4096; i++) {
            is[i] = hashMapPalette.idFor(this.get(i));
        }

        NbtList nbtList = new NbtList();
        hashMapPalette.write(nbtList);
        nbtCompound.put("Palette", nbtList);
        int j = Math.max(4, MathHelper.log2DeBruijn(nbtList.size()));
        BitStorage bitStorage = new BitStorage(j, 4096);

        for (int k = 0; k < is.length; k++) {
            bitStorage.set(k, is[k]);
        }

        nbtCompound.putLongArray("BlockStates", bitStorage.getRaw());
    }

    public int getSerializedSize() {
        return 1 + this.palette.getSerializedSize() + PacketByteBuf.getVarIntSizeBytes(this.storage.getSize()) + this.storage.getRaw().length * 8;
    }
}

