package net.minecraft.world.chunk;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.PacketByteBuf;

public class LinearPalette implements Palette {
    private final BlockState[] values;
    private final PaletteResizer resizer;
    private final int bits;
    private int size;

    public LinearPalette(int i, PaletteResizer paletteResizer) {
        this.values = new BlockState[1 << i];
        this.bits = i;
        this.resizer = paletteResizer;
    }

    @Override
    public int idFor(BlockState blockState) {
        for (int i = 0; i < this.size; i++) {
            if (this.values[i] == blockState) {
                return i;
            }
        }

        int j = this.size;
        if (j < this.values.length) {
            this.values[j] = blockState;
            this.size++;
            return j;
        } else {
            return this.resizer.resize(this.bits + 1, blockState);
        }
    }

    @Nullable
    @Override
    public BlockState valueFor(int i) {
        return i >= 0 && i < this.size ? this.values[i] : null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void read(PacketByteBuf packetByteBuf) {
        this.size = packetByteBuf.readVarInt();

        for (int i = 0; i < this.size; i++) {
            this.values[i] = Block.STATE_REGISTRY.get(packetByteBuf.readVarInt());
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) {
        packetByteBuf.writeVarInt(this.size);

        for (int i = 0; i < this.size; i++) {
            packetByteBuf.writeVarInt(Block.serialize(this.values[i]));
        }
    }

    @Override
    public int getSerializedSize() {
        int i = PacketByteBuf.getVarIntSizeBytes(this.getSize());

        for (int j = 0; j < this.getSize(); j++) {
            i += PacketByteBuf.getVarIntSizeBytes(Block.serialize(this.values[j]));
        }

        return i;
    }

    public int getSize() {
        return this.size;
    }

    @Override
    public void read(NbtList nbtList) {
        for (int i = 0; i < nbtList.size(); i++) {
            this.values[i] = NbtUtils.readBlockState(nbtList.getCompound(i));
        }

        this.size = nbtList.size();
    }
}

