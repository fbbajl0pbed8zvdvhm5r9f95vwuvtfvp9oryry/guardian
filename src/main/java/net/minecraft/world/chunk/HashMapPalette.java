package net.minecraft.world.chunk;

import java.util.function.Function;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.CrudeIncrementalIntIdentityHashMap;
import net.minecraft.util.Id2ObjectBiMap;

public class HashMapPalette<T> implements Palette<T> {
    private final Id2ObjectBiMap<T> registry;
    private final CrudeIncrementalIntIdentityHashMap<T> values;
    private final PaletteResizer<T> resizer;
    private final Function<NbtCompound, T> reader;
    private final Function<T, NbtCompound> writer;
    private final int bits;

    public HashMapPalette(
        Id2ObjectBiMap<T> id2ObjectBiMap, int i, PaletteResizer<T> paletteResizer, Function<NbtCompound, T> function, Function<T, NbtCompound> function2
    ) {
        this.registry = id2ObjectBiMap;
        this.bits = i;
        this.resizer = paletteResizer;
        this.reader = function;
        this.writer = function2;
        this.values = new CrudeIncrementalIntIdentityHashMap<>(1 << i);
    }

    @Override
    public int idFor(T object) {
        int i = this.values.getId(object);
        if (i == -1) {
            i = this.values.add(object);
            if (i >= 1 << this.bits) {
                i = this.resizer.onResize(this.bits + 1, object);
            }
        }

        return i;
    }

    @Override
    public boolean m_5444297(T object) {
        return this.values.getId(object) != -1;
    }

    @Nullable
    @Override
    public T valueFor(int i) {
        return this.values.get(i);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void read(PacketByteBuf packetByteBuf) {
        this.values.clear();
        int i = packetByteBuf.readVarInt();

        for (int j = 0; j < i; j++) {
            this.values.add(this.registry.get(packetByteBuf.readVarInt()));
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) {
        int i = this.getSize();
        packetByteBuf.writeVarInt(i);

        for (int j = 0; j < i; j++) {
            packetByteBuf.writeVarInt(this.registry.getId(this.values.get(j)));
        }
    }

    @Override
    public int getSerializedSize() {
        int i = PacketByteBuf.getVarIntSizeBytes(this.getSize());

        for (int j = 0; j < this.getSize(); j++) {
            i += PacketByteBuf.getVarIntSizeBytes(this.registry.getId(this.values.get(j)));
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
            this.values.add(this.reader.apply(nbtList.getCompound(i)));
        }
    }

    public void write(NbtList nbtList) {
        for (int i = 0; i < this.getSize(); i++) {
            nbtList.add(this.writer.apply(this.values.get(i)));
        }
    }
}

