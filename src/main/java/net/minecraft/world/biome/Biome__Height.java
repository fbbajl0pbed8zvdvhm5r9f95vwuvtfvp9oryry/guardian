package net.minecraft.world.biome;

public class Biome__Height {
    public float baseHeight;
    public float heightModifier;

    public Biome__Height(float var1, float var2) {
        this.baseHeight = var1;
        this.heightModifier = var2;
    }

    public Biome__Height diminish() {
        return new Biome__Height(this.baseHeight * 0.8F, this.heightModifier * 0.6F);
    }
}

