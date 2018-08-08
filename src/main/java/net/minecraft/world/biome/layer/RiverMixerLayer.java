package net.minecraft.world.biome.layer;

import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.area.Area;
import net.minecraft.world.biome.area.ParentArea;
import net.minecraft.world.biome.context.Context;
import net.minecraft.world.biome.layer.traits.AreaTransformer2;
import net.minecraft.world.biome.layer.traits.DimensionOffset0Transformer;

public enum RiverMixerLayer implements AreaTransformer2, DimensionOffset0Transformer {
    INSTANCE;

    private static final int DEEP_OCEAN = Registry.BIOME.getId(Biomes.FROZEN_RIVER);
    private static final int ICE_FLATS = Registry.BIOME.getId(Biomes.ICE_FLATS);
    private static final int MUSHROOM_ISLAND = Registry.BIOME.getId(Biomes.MUSHROOM_ISLAND);
    private static final int MUSHROOM_ISLAND_SHORE = Registry.BIOME.getId(Biomes.MUSHROOM_ISLAND_SHORE);
    private static final int RIVER = Registry.BIOME.getId(Biomes.RIVER);

    @Override
    public int applyPixel(Context context, ParentArea parentArea, Area area, Area area2, int i, int j) {
        int k = area.get(i, j);
        int l = area2.get(i, j);
        if (Layers.isOcean(k)) {
            return k;
        }

        if (l == RIVER) {
            if (k == ICE_FLATS) {
                return DEEP_OCEAN;
            } else {
                return k != MUSHROOM_ISLAND && k != MUSHROOM_ISLAND_SHORE ? l & 0xFF : MUSHROOM_ISLAND_SHORE;
            }
        } else {
            return k;
        }
    }
}

