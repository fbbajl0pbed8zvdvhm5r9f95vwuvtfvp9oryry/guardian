package net.minecraft.block.entity;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.WeightedPicker__Entry;

class MobSpawnerBlockEntity__Entry extends WeightedPicker__Entry {
    public final NbtCompound properties;
    public final String type;

    public MobSpawnerBlockEntity__Entry(MobSpawnerBlockEntity var1, NbtCompound var2) {
        super(var2.getInt("Weight"));
        this.behavior = var1;
        this.properties = var2.getCompound("Properties");
        this.type = var2.getString("Type");
    }

    public MobSpawnerBlockEntity__Entry(MobSpawnerBlockEntity var1, NbtCompound var2, String var3) {
        super(1);
        this.behavior = var1;
        this.properties = var2;
        this.type = var3;
    }

    public NbtCompound toNbt() {
        NbtCompound var1 = new NbtCompound();
        var1.putCompound("Properties", this.properties);
        var1.putString("Type", this.type);
        var1.putInt("Weight", this.weight);
        return var1;
    }
}

