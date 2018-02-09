package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.area.Area;
import net.minecraft.world.biome.area.ParentArea;
import net.minecraft.world.biome.context.Context;
import net.minecraft.world.biome.layer.traits.AreaTransformer2;
import net.minecraft.world.biome.layer.traits.DimensionOffset0Transformer;

public enum OceanRiverMixerLayer implements AreaTransformer2, DimensionOffset0Transformer {
    INSTANCE;

    private static final int DEEP_OCEAN = Biome.getId(Biomes.DEEP_OCEAN);
    private static final int FROZEN_RIVER = Biome.getId(Biomes.FROZEN_RIVER);
    private static final int ICE_FLATS = Biome.getId(Biomes.ICE_FLATS);
    private static final int MUSHROOM_ISLAND = Biome.getId(Biomes.MUSHROOM_ISLAND);
    private static final int MUSHROOM_ISLAND_SHORE = Biome.getId(Biomes.MUSHROOM_ISLAND_SHORE);
    private static final int OCEAN = Biome.getId(Biomes.OCEAN);
    private static final int RIVER = Biome.getId(Biomes.RIVER);

    @Override
    public int applyPixel(Context context, ParentArea parentArea, Area area, Area area2, int i, int j) {
        int k = area.get(i, j);
        int l = area2.get(i, j);
        if (k == OCEAN || k == DEEP_OCEAN) {
            return k;
        } else if (l != RIVER) {
            return k;
        } else if (k == ICE_FLATS) {
            return FROZEN_RIVER;
        } else {
            return k != MUSHROOM_ISLAND && k != MUSHROOM_ISLAND_SHORE ? l & 0xFF : MUSHROOM_ISLAND_SHORE;
        }
    }
}

