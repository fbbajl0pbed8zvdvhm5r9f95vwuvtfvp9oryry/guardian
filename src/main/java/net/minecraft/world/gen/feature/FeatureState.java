package net.minecraft.world.gen.feature;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.PersistentState;

public class FeatureState extends PersistentState {
    private NbtCompound features = new NbtCompound();

    public FeatureState(String var1) {
        super(var1);
    }

    @Override
    public void fromNbt(NbtCompound var1) {
        this.features = var1.getCompound("Features");
    }

    @Override
    public void toNbt(NbtCompound var1) {
        var1.put("Features", this.features);
    }

    public void putFeature(NbtCompound var1, int var2, int var3) {
        this.features.put(format(var2, var3), var1);
    }

    public static String format(int var0, int var1) {
        return "[" + var0 + "," + var1 + "]";
    }

    public NbtCompound getFeatures() {
        return this.features;
    }
}

