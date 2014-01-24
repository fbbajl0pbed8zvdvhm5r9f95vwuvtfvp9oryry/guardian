package net.minecraft.world.gen.feature;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.saveddata.SavedData;

public class SavedFeatureData extends SavedData {
    private NbtCompound features = new NbtCompound();

    public SavedFeatureData(String var1) {
        super(var1);
    }

    @Override
    public void readNbt(NbtCompound var1) {
        this.features = var1.getCompound("Features");
    }

    @Override
    public void writeNbt(NbtCompound var1) {
        var1.put("Features", this.features);
    }

    public void put(NbtCompound var1, int var2, int var3) {
        this.features.put(toKey(var2, var3), var1);
    }

    public static String toKey(int var0, int var1) {
        return "[" + var0 + "," + var1 + "]";
    }

    public NbtCompound getFeatures() {
        return this.features;
    }
}

