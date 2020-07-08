package net.minecraft.world.level.newbiome.layer;

import net.minecraft.data.BuiltinRegistries;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.newbiome.context.Context;
import net.minecraft.world.level.newbiome.layer.traits.C0Transformer;

public class BiomeInitLayer implements C0Transformer {
    private static final int BIRCH_FOREST;
    private static final int DESERT;
    private static final int MOUNTAINS;
    private static final int FOREST;
    private static final int SNOWY_TUNDRA;
    private static final int JUNGLE;
    private static final int BADLANDS_PLATEAU;
    private static final int WOODED_BADLANDS_PLATEAU;
    private static final int MUSHROOM_FIELDS;
    private static final int PLAINS;
    private static final int GIANT_TREE_TAIGA;
    private static final int DARK_FOREST;
    private static final int SAVANNA;
    private static final int SWAMP;
    private static final int TAIGA;
    private static final int SNOWY_TAIGA;
    private static final int[] LEGACY_WARM_BIOMES;
    private static final int[] WARM_BIOMES;
    private static final int[] MEDIUM_BIOMES;
    private static final int[] COLD_BIOMES;
    private static final int[] ICE_BIOMES;
    private int[] warmBiomes;

    public BiomeInitLayer(boolean bl) {
        this.warmBiomes = WARM_BIOMES;
        if (bl) {
            this.warmBiomes = LEGACY_WARM_BIOMES;
        }

    }

    public int apply(Context context, int i) {
        int j = (i & 3840) >> 8;
        i &= -3841;
        if (!Layers.isOcean(i) && i != MUSHROOM_FIELDS) {
            switch (i) {
                case 1:
                    if (j > 0) {
                        return context.nextRandom(3) == 0 ? BADLANDS_PLATEAU : WOODED_BADLANDS_PLATEAU;
                    }

                    return this.warmBiomes[context.nextRandom(this.warmBiomes.length)];
                case 2:
                    if (j > 0) {
                        return JUNGLE;
                    }

                    return MEDIUM_BIOMES[context.nextRandom(MEDIUM_BIOMES.length)];
                case 3:
                    if (j > 0) {
                        return GIANT_TREE_TAIGA;
                    }

                    return COLD_BIOMES[context.nextRandom(COLD_BIOMES.length)];
                case 4:
                    return ICE_BIOMES[context.nextRandom(ICE_BIOMES.length)];
                default:
                    return MUSHROOM_FIELDS;
            }
        } else {
            return i;
        }
    }

    static {
        BIRCH_FOREST = BuiltinRegistries.BIOME.getId(Biomes.BIRCH_FOREST);
        DESERT = BuiltinRegistries.BIOME.getId(Biomes.DESERT);
        MOUNTAINS = BuiltinRegistries.BIOME.getId(Biomes.MOUNTAINS);
        FOREST = BuiltinRegistries.BIOME.getId(Biomes.FOREST);
        SNOWY_TUNDRA = BuiltinRegistries.BIOME.getId(Biomes.SNOWY_TUNDRA);
        JUNGLE = BuiltinRegistries.BIOME.getId(Biomes.JUNGLE);
        BADLANDS_PLATEAU = BuiltinRegistries.BIOME.getId(Biomes.BADLANDS_PLATEAU);
        WOODED_BADLANDS_PLATEAU = BuiltinRegistries.BIOME.getId(Biomes.WOODED_BADLANDS_PLATEAU);
        MUSHROOM_FIELDS = BuiltinRegistries.BIOME.getId(Biomes.MUSHROOM_FIELDS);
        PLAINS = BuiltinRegistries.BIOME.getId(Biomes.PLAINS);
        GIANT_TREE_TAIGA = BuiltinRegistries.BIOME.getId(Biomes.GIANT_TREE_TAIGA);
        DARK_FOREST = BuiltinRegistries.BIOME.getId(Biomes.DARK_FOREST);
        SAVANNA = BuiltinRegistries.BIOME.getId(Biomes.SAVANNA);
        SWAMP = BuiltinRegistries.BIOME.getId(Biomes.SWAMP);
        TAIGA = BuiltinRegistries.BIOME.getId(Biomes.TAIGA);
        SNOWY_TAIGA = BuiltinRegistries.BIOME.getId(Biomes.SNOWY_TAIGA);
        LEGACY_WARM_BIOMES = new int[]{DESERT, FOREST, MOUNTAINS, SWAMP, PLAINS, TAIGA};
        WARM_BIOMES = new int[]{DESERT, DESERT, DESERT, SAVANNA, SAVANNA, PLAINS};
        MEDIUM_BIOMES = new int[]{FOREST, DARK_FOREST, MOUNTAINS, PLAINS, BIRCH_FOREST, SWAMP};
        COLD_BIOMES = new int[]{FOREST, MOUNTAINS, TAIGA, PLAINS};
        ICE_BIOMES = new int[]{SNOWY_TUNDRA, SNOWY_TUNDRA, SNOWY_TUNDRA, SNOWY_TAIGA};
    }
}

