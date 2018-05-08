package net.minecraft.world.biome.source;

import com.google.common.collect.Sets;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.settings.FixedBiomeSourceSettings;
import net.minecraft.world.gen.structure.StructureFeature;

public class FixedBiomeSource extends BiomeSource {
    private final Biome biome;

    public FixedBiomeSource(FixedBiomeSourceSettings fixedBiomeSourceSettings) {
        this.biome = fixedBiomeSourceSettings.getBiome();
    }

    @Override
    public Biome getBiome(BlockPos blockPos, @Nullable Biome biome) {
        return this.biome;
    }

    @Override
    public Biome[] getNoiseBiomes(int i, int j, int k, int l) {
        return this.getBiomes(i, j, k, l);
    }

    @Override
    public Biome[] getBiomes(int i, int j, int k, int l, boolean bl) {
        Biome[] biomes = new Biome[k * l];
        Arrays.fill(biomes, 0, k * l, this.biome);
        return biomes;
    }

    @Nullable
    @Override
    public BlockPos findBiome(int i, int j, int k, List<Biome> list, Random random) {
        return list.contains(this.biome) ? new BlockPos(i - k + random.nextInt(k * 2 + 1), 0, j - k + random.nextInt(k * 2 + 1)) : null;
    }

    @Override
    public boolean canGenerateStructure(StructureFeature<?> structureFeature) {
        return this.allowedStructures.computeIfAbsent(structureFeature, this.biome::hasStructure);
    }

    @Override
    public Set<BlockState> getSurfaceBlocks() {
        if (this.surfaceBlocks.isEmpty()) {
            this.surfaceBlocks.add(this.biome.getSurfaceBuilderConfig().getTopMaterial());
        }

        return this.surfaceBlocks;
    }

    @Override
    public Set<Biome> getBiomesWithin(int i, int j, int k) {
        return Sets.newHashSet(this.biome);
    }
}

