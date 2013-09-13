package net.minecraft.world.gen.feature;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.saveddata.SavedData;

public class SavedFeatureData extends SavedData {
    private NbtCompound features = new NbtCompound("Features");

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
        String var4 = this.toKey(var2, var3);
        var1.setName(var4);
        this.features.put(var4, var1);
    }

    public String toKey(int var1, int var2) {
        return "[" + var1 + "," + var2 + "]";
    }

    public NbtCompound getFeatures() {
        return this.features;
    }
}

