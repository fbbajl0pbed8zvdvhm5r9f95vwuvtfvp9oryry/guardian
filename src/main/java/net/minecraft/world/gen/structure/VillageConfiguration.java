package net.minecraft.world.gen.structure;

import net.minecraft.world.gen.Configuration;

public class VillageConfiguration implements Configuration {
    public final int size;
    public final VillagePieces.Variant variant;

    public VillageConfiguration(int i, VillagePieces.Variant variant) {
        this.size = i;
        this.variant = variant;
    }
}

