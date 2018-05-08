package net.minecraft.world.biome.source;

import com.google.common.collect.Sets;
import java.util.List;
import java.util.Random;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.settings.CheckerboardBiomeSourceSettings;
import net.minecraft.world.gen.structure.StructureFeature;

public class CheckerboardBiomeSource extends BiomeSource {
    private final Biome[] biomes;
    private final int size;

    public CheckerboardBiomeSource(CheckerboardBiomeSourceSettings checkerboardBiomeSourceSettings) {
        this.biomes = checkerboardBiomeSourceSettings.getBiomes();
        this.size = checkerboardBiomeSourceSettings.getSize() + 4;
    }

    @Override
    public Biome getBiome(BlockPos blockPos, @Nullable Biome biome) {
        return this.biomes[Math.abs(((blockPos.getX() >> this.size) + (blockPos.getZ() >> this.size)) % this.biomes.length)];
    }

    @Override
    public Biome[] getNoiseBiomes(int i, int j, int k, int l) {
        return this.getBiomes(i, j, k, l);
    }

    @Override
    public Biome[] getBiomes(int i, int j, int k, int l, boolean bl) {
        Biome[] biomes = new Biome[k * l];

        for (int m = 0; m < l; m++) {
            for (int n = 0; n < k; n++) {
                int o = Math.abs(((i + m >> this.size) + (j + n >> this.size)) % this.biomes.length);
                Biome biome = this.biomes[o];
                biomes[m * k + n] = biome;
            }
        }

        return biomes;
    }

    @Nullable
    @Override
    public BlockPos findBiome(int i, int j, int k, List<Biome> list, Random random) {
        return null;
    }

    @Override
    public boolean canGenerateStructure(StructureFeature<?> structureFeature) {
        return this.allowedStructures.computeIfAbsent(structureFeature, structureFeaturex -> {
            for (Biome biome : this.biomes) {
                if (biome.hasStructure(structureFeaturex)) {
                    return true;
                }
            }

            return false;
        });
    }

    @Override
    public Set<BlockState> getSurfaceBlocks() {
        if (this.surfaceBlocks.isEmpty()) {
            for (Biome biome : this.biomes) {
                this.surfaceBlocks.add(biome.getSurfaceBuilderConfig().getTopMaterial());
            }
        }

        return this.surfaceBlocks;
    }

    @Override
    public Set<Biome> getBiomesWithin(int i, int j, int k) {
        return Sets.newHashSet(this.biomes);
    }
}

