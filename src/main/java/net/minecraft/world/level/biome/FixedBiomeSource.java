package net.minecraft.world.level.biome;

import com.google.common.collect.Sets;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.StructureFeature;

public class FixedBiomeSource extends BiomeSource {
    private final Biome biome;

    public FixedBiomeSource(FixedBiomeSourceSettings fixedBiomeSourceSettings) {
        this.biome = fixedBiomeSourceSettings.getBiome();
    }

    public Biome getBiome(int i, int j) {
        return this.biome;
    }

    public Biome[] getBiomeBlock(int i, int j, int k, int l, boolean bl) {
        Biome[] biomes = new Biome[k * l];
        Arrays.fill(biomes, 0, k * l, this.biome);
        return biomes;
    }

    @Nullable
    public BlockPos findBiome(int i, int j, int k, List<Biome> list, Random random) {
        return list.contains(this.biome) ? new BlockPos(i - k + random.nextInt(k * 2 + 1), 0, j - k + random.nextInt(k * 2 + 1)) : null;
    }

    public boolean canGenerateStructure(StructureFeature<?> structureFeature) {
        Map var10000 = this.supportedStructures;
        Biome var10002 = this.biome;
        var10002.getClass();
        return (Boolean)var10000.computeIfAbsent(structureFeature, var10002::isValidStart);
    }

    public Set<BlockState> getSurfaceBlocks() {
        if (this.surfaceBlocks.isEmpty()) {
            this.surfaceBlocks.add(this.biome.getSurfaceBuilderConfig().getTopMaterial());
        }

        return this.surfaceBlocks;
    }

    public Set<Biome> getBiomesWithin(int i, int j, int k) {
        return Sets.newHashSet((Object[])(this.biome));
    }
}

