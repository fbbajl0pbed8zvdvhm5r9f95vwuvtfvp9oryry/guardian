package net.minecraft.world.chunk;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.PacketByteBuf;

public class GlobalPalette implements Palette {
    @Override
    public int idFor(BlockState blockState) {
        int i = Block.STATE_REGISTRY.getId(blockState);
        return i == -1 ? 0 : i;
    }

    @Override
    public BlockState valueFor(int i) {
        BlockState blockState = Block.STATE_REGISTRY.get(i);
        return blockState == null ? Blocks.AIR.defaultState() : blockState;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void read(PacketByteBuf packetByteBuf) {
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) {
    }

    @Override
    public int getSerializedSize() {
        return PacketByteBuf.getVarIntSizeBytes(0);
    }

    @Override
    public void read(NbtList nbtList) {
    }
}

