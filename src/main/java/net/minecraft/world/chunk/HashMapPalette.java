package net.minecraft.world.chunk;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.CrudeIncrementalIntIdentityHashMap;

public class HashMapPalette implements Palette {
    private final CrudeIncrementalIntIdentityHashMap<BlockState> values;
    private final PaletteResizer resizer;
    private final int bits;

    public HashMapPalette(int i, PaletteResizer paletteResizer) {
        this.bits = i;
        this.resizer = paletteResizer;
        this.values = new CrudeIncrementalIntIdentityHashMap<>(1 << i);
    }

    @Override
    public int idFor(BlockState blockState) {
        int i = this.values.getId(blockState);
        if (i == -1) {
            i = this.values.add(blockState);
            if (i >= 1 << this.bits) {
                i = this.resizer.resize(this.bits + 1, blockState);
            }
        }

        return i;
    }

    @Nullable
    @Override
    public BlockState valueFor(int i) {
        return this.values.get(i);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void read(PacketByteBuf packetByteBuf) {
        this.values.clear();
        int i = packetByteBuf.readVarInt();

        for (int j = 0; j < i; j++) {
            this.values.add(Block.STATE_REGISTRY.get(packetByteBuf.readVarInt()));
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) {
        int i = this.getSize();
        packetByteBuf.writeVarInt(i);

        for (int j = 0; j < i; j++) {
            packetByteBuf.writeVarInt(Block.serialize(this.values.get(j)));
        }
    }

    @Override
    public int getSerializedSize() {
        int i = PacketByteBuf.getVarIntSizeBytes(this.getSize());

        for (int j = 0; j < this.getSize(); j++) {
            i += PacketByteBuf.getVarIntSizeBytes(Block.serialize(this.values.get(j)));
        }

        return i;
    }

    public int getSize() {
        return this.values.size();
    }

    @Override
    public void read(NbtList nbtList) {
        this.values.clear();

        for (int i = 0; i < nbtList.size(); i++) {
            this.values.add(NbtUtils.readBlockState(nbtList.getCompound(i)));
        }
    }

    public void write(NbtList nbtList) {
        for (int i = 0; i < this.getSize(); i++) {
            nbtList.addElement(NbtUtils.writeBlockState(new NbtCompound(), this.values.get(i)));
        }
    }
}

