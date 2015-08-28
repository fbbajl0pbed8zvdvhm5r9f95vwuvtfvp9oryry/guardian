package net.minecraft.world.chunk;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.network.PacketByteBuf;

class GlobalPalette implements Palette {
    @Override
    public int idFor(BlockState blockState) {
        return Block.STATE_REGISTRY.getId(blockState);
    }

    @Override
    public BlockState valueFor(int i) {
        return Block.STATE_REGISTRY.get(i);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void read(PacketByteBuf packetByteBuf) {
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) {
    }
}

