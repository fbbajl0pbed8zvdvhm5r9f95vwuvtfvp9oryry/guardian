package net.minecraft.block.spawner;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.util.WeightedPicker;

public class MobSpawnerEntry extends WeightedPicker.Entry {
    private final NbtCompound properties;

    public MobSpawnerEntry() {
        super(1);
        this.properties = new NbtCompound();
        this.properties.putString("id", "minecraft:pig");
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
        if (!this.properties.contains("id", 8)) {
            this.properties.putString("id", "minecraft:pig");
        } else if (!this.properties.getString("id").contains(":")) {
            this.properties.putString("id", new Identifier(this.properties.getString("id")).toString());
        }

        nbtCompound.put("Entity", this.properties);
        nbtCompound.putInt("Weight", this.weight);
        return nbtCompound;
    }

    public NbtCompound getProperties() {
        return this.properties;
    }
}

