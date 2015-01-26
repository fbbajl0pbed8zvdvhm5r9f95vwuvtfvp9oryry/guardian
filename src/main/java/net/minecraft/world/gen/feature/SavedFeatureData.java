package net.minecraft.world.gen.feature;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.saveddata.SavedData;

public class SavedFeatureData extends SavedData {
    private NbtCompound features = new NbtCompound();

    public SavedFeatureData(String string) {
        super(string);
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        this.features = nbtCompound.getCompound("Features");
    }

    @Override
    public void writeNbt(NbtCompound nbtCompound) {
        nbtCompound.put("Features", this.features);
    }

    public void put(NbtCompound nbtCompound, int i, int j) {
        this.features.put(toKey(i, j), nbtCompound);
    }

    public static String toKey(int i, int j) {
        return "[" + i + "," + j + "]";
    }

    public NbtCompound getFeatures() {
        return this.features;
    }
}

