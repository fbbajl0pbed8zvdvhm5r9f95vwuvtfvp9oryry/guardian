package net.minecraft.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class BeaconBlockEntity__BeamSection {
    private final float[] color;
    private int height;

    public BeaconBlockEntity__BeamSection(float[] var1) {
        this.color = var1;
        this.height = 1;
    }

    protected void incrementHeight() {
        this.height++;
    }

    public float[] getColor() {
        return this.color;
    }

    @Environment(EnvType.CLIENT)
    public int getHeight() {
        return this.height;
    }
}

