package net.minecraft.world.chunk;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.network.PacketByteBuf;

public class HashMapPalette {
    private static final Integer[] PALETTE_SIZES = new Integer[]{15, 255, 4095};
    private HashMapPalette.BlockStateList values = new HashMapPalette.BlockStateList();
    private int size;
    private List<Integer> nextPaletteSizes = Lists.newArrayList(PALETTE_SIZES);
    private HashMapPalette.PaletteResizer resizer;

    public HashMapPalette(HashMapPalette.PaletteResizer paletteResizer) {
        this.resizer = paletteResizer;
        this.values.setBlockState(Blocks.AIR.defaultState(), 0);
        this.size++;
    }

    public BlockState idFor(int i) {
        BlockState blockState = this.values.getBlockState(i);
        return blockState == null ? Blocks.AIR.defaultState() : blockState;
    }

    public int valueFor(BlockState blockState) {
        int i = this.values.indexOfBlockState(blockState);
        if (i == -1) {
            i = this.size;
            this.values.setBlockState(blockState, i);
            if (!this.nextPaletteSizes.isEmpty() && this.size > this.nextPaletteSizes.get(0)) {
                this.nextPaletteSizes.remove(0);
                this.resizer = this.resizer.resize(this.nextPaletteSizes.get(0));
            }

            this.size++;
        }

        return i;
    }

    public void write(PacketByteBuf packetByteBuf) {
        packetByteBuf.writeVarInt(this.size);

        for (int i = 0; i < this.size; i++) {
            packetByteBuf.writeVarInt(Block.STATE_REGISTRY.getId(this.values.getBlockState(i)));
        }
    }

    @Environment(EnvType.CLIENT)
    public void read(PacketByteBuf packetByteBuf) {
        this.size = packetByteBuf.readVarInt();
        this.values = new HashMapPalette.BlockStateList();

        for (int i = 0; i < this.size; i++) {
            this.values.setBlockState(Block.STATE_REGISTRY.get(packetByteBuf.readVarInt()), i);
        }

        this.nextPaletteSizes.clear();
        int j = 0;

        for (int k = PALETTE_SIZES.length; j < k; j++) {
            if (this.size - 1 <= PALETTE_SIZES[j]) {
                this.nextPaletteSizes.add(PALETTE_SIZES[j]);
            }
        }
    }

    static class BlockStateList extends ArrayList<BlockState> {
        public BlockStateList() {
            super(16);
        }

        public void setBlockState(BlockState blockState, int i) {
            while (this.size() <= i) {
                this.add(null);
            }

            this.set(i, blockState);
        }

        public int indexOfBlockState(BlockState blockState) {
            return this.indexOf(blockState);
        }

        public final BlockState getBlockState(int i) {
            return i >= 0 && i < this.size() ? this.get(i) : null;
        }
    }

    public interface PaletteResizer {
        PalettedContainer resize(int i);
    }
}

