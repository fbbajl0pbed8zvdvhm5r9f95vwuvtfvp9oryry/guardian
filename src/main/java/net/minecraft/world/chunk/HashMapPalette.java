package net.minecraft.world.chunk;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.CrudeIncrementalIntIdentityHashMap;

public class HashMapPalette {
    private static final Integer[] PALETTE_SIZES = new Integer[]{15, 255, 4095};
    private CrudeIncrementalIntIdentityHashMap<BlockState> values = new CrudeIncrementalIntIdentityHashMap<>(16);
    private int size = 0;
    private List<Integer> nextPaletteSizes = Lists.newArrayList(PALETTE_SIZES);
    private HashMapPalette.PaletteResizer resizer;

    public HashMapPalette(HashMapPalette.PaletteResizer paletteResizer) {
        this.resizer = paletteResizer;
        this.values.put(Blocks.AIR.defaultState(), 0);
        this.size++;
    }

    public BlockState idFor(int i) {
        BlockState blockState = this.values.get(i);
        return blockState == null ? Blocks.AIR.defaultState() : blockState;
    }

    public int valueFor(BlockState blockState) {
        int i = this.values.getId(blockState);
        if (i == -1) {
            i = this.size;
            this.values.put(blockState, i);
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

        for (BlockState blockState : this.values) {
            packetByteBuf.writeVarInt(Block.STATE_REGISTRY.getId(blockState));
            packetByteBuf.writeVarInt(this.values.getId(blockState));
        }
    }

    @Environment(EnvType.CLIENT)
    public void read(PacketByteBuf packetByteBuf) {
        this.size = packetByteBuf.readVarInt();
        this.values = new CrudeIncrementalIntIdentityHashMap<>();

        for (int i = 0; i < this.size; i++) {
            int j = packetByteBuf.readVarInt();
            int k = packetByteBuf.readVarInt();
            this.values.put(Block.STATE_REGISTRY.get(j), k);
        }

        this.nextPaletteSizes.clear();
        int l = 0;

        for (int m = PALETTE_SIZES.length; l < m; l++) {
            if (this.size - 1 <= PALETTE_SIZES[l]) {
                this.nextPaletteSizes.add(PALETTE_SIZES[l]);
            }
        }
    }

    public interface PaletteResizer {
        PalettedContainer resize(int i);
    }
}

