package net.minecraft.util.collection;

import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.nbt.NbtCompound;

class class_1310 extends Weight {
    public final NbtCompound nbtCompound;
    public final String type;

    public class_1310(MobSpawnerBlockEntity var1, NbtCompound var2) {
        super(var2.getInt("Weight"));
        this.mobSpawner = var1;
        this.nbtCompound = var2.getCompound("Properties");
        this.type = var2.getString("Type");
    }

    public class_1310(MobSpawnerBlockEntity var1, NbtCompound var2, String var3) {
        super(1);
        this.mobSpawner = var1;
        this.nbtCompound = var2;
        this.type = var3;
    }

    public NbtCompound toTag() {
        NbtCompound var1 = new NbtCompound();
        var1.put("Properties", this.nbtCompound);
        var1.putString("Type", this.type);
        var1.putInt("Weight", this.weight);
        return var1;
    }
}

