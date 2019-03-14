package net.minecraft.world.chunk;

import java.util.Arrays;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Id2ObjectBiMap;

public class LinearPalette<T> implements Palette<T> {
    private final Id2ObjectBiMap<T> registry;
    private final T[] values;
    private final PaletteResizer<T> resizer;
    private final Function<NbtCompound, T> reader;
    private final int bits;
    private int size;

    public LinearPalette(Id2ObjectBiMap<T> id2ObjectBiMap, int i, PaletteResizer<T> paletteResizer, Function<NbtCompound, T> function) {
        this.registry = id2ObjectBiMap;
        this.values = (T[])(new Object[1 << i]);
        this.bits = i;
        this.resizer = paletteResizer;
        this.reader = function;
    }

    @Override
    public int idFor(T object) {
        for (int i = 0; i < this.size; i++) {
            if (this.values[i] == object) {
                return i;
            }
        }

        int j = this.size;
        if (j < this.values.length) {
            this.values[j] = object;
            this.size++;
            return j;
        } else {
            return this.resizer.onResize(this.bits + 1, object);
        }
    }

    @Override
    public boolean m_5444297(T object) {
        return Arrays.<Object>stream(this.values).anyMatch(object2 -> object2 == object);
    }

    @Nullable
    @Override
    public T valueFor(int i) {
        return i >= 0 && i < this.size ? this.values[i] : null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void read(PacketByteBuf packetByteBuf) {
        this.size = packetByteBuf.readVarInt();

        for (int i = 0; i < this.size; i++) {
            this.values[i] = this.registry.get(packetByteBuf.readVarInt());
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) {
        packetByteBuf.writeVarInt(this.size);

        for (int i = 0; i < this.size; i++) {
            packetByteBuf.writeVarInt(this.registry.getId(this.values[i]));
        }
    }

    @Override
    public int getSerializedSize() {
        int i = PacketByteBuf.getVarIntSizeBytes(this.getSize());

        for (int j = 0; j < this.getSize(); j++) {
            i += PacketByteBuf.getVarIntSizeBytes(this.registry.getId(this.values[j]));
        }

        return i;
    }

    public int getSize() {
        return this.size;
    }

    @Override
    public void read(NbtList nbtList) {
        for (int i = 0; i < nbtList.size(); i++) {
            this.values[i] = this.reader.apply(nbtList.getCompound(i));
        }

        this.size = nbtList.size();
    }
}

