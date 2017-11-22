package net.minecraft.world.chunk;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.PacketByteBuf;

public interface Palette {
    int idFor(BlockState blockState);

    @Nullable
    BlockState valueFor(int i);

    @Environment(EnvType.CLIENT)
    void read(PacketByteBuf packetByteBuf);

    void write(PacketByteBuf packetByteBuf);

    int getSerializedSize();

    void read(NbtList nbtList);
}

