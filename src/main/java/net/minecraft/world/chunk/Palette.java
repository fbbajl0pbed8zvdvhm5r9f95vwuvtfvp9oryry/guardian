package net.minecraft.world.chunk;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.network.PacketByteBuf;

public interface Palette {
    int idFor(BlockState blockState);

    BlockState valueFor(int i);

    @Environment(EnvType.CLIENT)
    void read(PacketByteBuf packetByteBuf);

    void write(PacketByteBuf packetByteBuf);

    int getSerializedSize();
}

