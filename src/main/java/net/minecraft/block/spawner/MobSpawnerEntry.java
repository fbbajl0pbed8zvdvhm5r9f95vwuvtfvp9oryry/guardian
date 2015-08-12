package net.minecraft.block.spawner;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.WeightedPicker;

public class MobSpawnerEntry extends WeightedPicker.Entry {
    private final NbtCompound properties;

    public MobSpawnerEntry() {
        super(1);
        this.properties = new NbtCompound();
        this.properties.putString("id", "Pig");
    }

    public MobSpawnerEntry(NbtCompound nbtCompound) {
        this(nbtCompound.contains("Weight", 99) ? nbtCompound.getInt("Weight") : 1, nbtCompound.getCompound("Entity"));
    }

    public MobSpawnerEntry(int i, NbtCompound nbtCompound) {
        super(i);
        this.properties = nbtCompound;
    }

    public NbtCompound toNbt() {
        NbtCompound nbtCompound = new NbtCompound();
        nbtCompound.put("Entity", this.properties);
        nbtCompound.putInt("Weight", this.weight);
        return nbtCompound;
    }

    public NbtCompound getProperties() {
        return this.properties;
    }
}

