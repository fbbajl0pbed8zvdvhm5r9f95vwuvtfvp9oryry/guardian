package net.minecraft.world.chunk;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Id2ObjectBiMap;

public class GlobalPalette<T> implements Palette<T> {
    private final Id2ObjectBiMap<T> registry;
    private final T defaultValue;

    public GlobalPalette(Id2ObjectBiMap<T> id2ObjectBiMap, T object) {
        this.registry = id2ObjectBiMap;
        this.defaultValue = object;
    }

    @Override
    public int idFor(T object) {
        int i = this.registry.getId(object);
        return i == -1 ? 0 : i;
    }

    @Override
    public boolean m_45603063(T object) {
        return true;
    }

    @Override
    public T valueFor(int i) {
        T object = this.registry.get(i);
        return object == null ? this.defaultValue : object;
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

