package net.minecraft.world.level.levelgen.structure.placement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Vec3i;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;

public record RandomSpreadStructurePlacement(int spacing, int separation, RandomSpreadType spreadType, int salt, Vec3i locateOffset)
    implements StructurePlacement {
    public static final Codec<RandomSpreadStructurePlacement> CODEC = RecordCodecBuilder.<RandomSpreadStructurePlacement>mapCodec(
            instance -> instance.group(
                    Codec.intRange(0, 4096).fieldOf("spacing").forGetter(RandomSpreadStructurePlacement::spacing),
                    Codec.intRange(0, 4096).fieldOf("separation").forGetter(RandomSpreadStructurePlacement::separation),
                    RandomSpreadType.CODEC.optionalFieldOf("spread_type", RandomSpreadType.LINEAR).forGetter(RandomSpreadStructurePlacement::spreadType),
                    ExtraCodecs.NON_NEGATIVE_INT.fieldOf("salt").forGetter(RandomSpreadStructurePlacement::salt),
                    Vec3i.offsetCodec(16).optionalFieldOf("locate_offset", Vec3i.ZERO).forGetter(RandomSpreadStructurePlacement::locateOffset)
                )
                .apply(instance, RandomSpreadStructurePlacement::new)
        )
        .flatXmap(
            randomSpreadStructurePlacement -> randomSpreadStructurePlacement.spacing <= randomSpreadStructurePlacement.separation
                ? DataResult.error("Spacing has to be larger than separation")
                : DataResult.success((RandomSpreadStructurePlacement)randomSpreadStructurePlacement),
            DataResult::success
        )
        .codec();

    public RandomSpreadStructurePlacement(int spacing, int seperation, RandomSpreadType spreadType, int salt) {
        this(spacing, seperation, spreadType, salt, Vec3i.ZERO);
    }

    public ChunkPos getPotentialFeatureChunk(long seed, int i, int j) {
        int k = this.spacing();
        int l = this.separation();
        int m = Math.floorDiv(i, k);
        int n = Math.floorDiv(j, k);
        WorldgenRandom worldgenRandom = new WorldgenRandom(new LegacyRandomSource(0L));
        worldgenRandom.setLargeFeatureWithSalt(seed, m, n, this.salt());
        int o = k - l;
        int p = this.spreadType().evaluate(worldgenRandom, o);
        int q = this.spreadType().evaluate(worldgenRandom, o);
        return new ChunkPos(m * k + p, n * k + q);
    }

    @Override
    public boolean isFeatureChunk(ChunkGenerator generator, long seed, int x, int z) {
        ChunkPos chunkPos = this.getPotentialFeatureChunk(seed, x, z);
        return chunkPos.x == x && chunkPos.z == z;
    }

    @Override
    public StructurePlacementType<?> type() {
        return StructurePlacementType.RANDOM_SPREAD;
    }
}

