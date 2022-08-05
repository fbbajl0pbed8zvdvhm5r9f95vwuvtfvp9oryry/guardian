package net.minecraft.world.level.levelgen.structure.placement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.WorldgenRandom;

public class RandomSpreadStructurePlacement extends StructurePlacement {
    public static final Codec<RandomSpreadStructurePlacement> CODEC = RecordCodecBuilder.<RandomSpreadStructurePlacement>mapCodec(
            instance -> placementCodec(instance)
                .and(
                    instance.group(
                        Codec.intRange(0, 4096).fieldOf("spacing").forGetter(RandomSpreadStructurePlacement::spacing),
                        Codec.intRange(0, 4096).fieldOf("separation").forGetter(RandomSpreadStructurePlacement::separation),
                        RandomSpreadType.CODEC.optionalFieldOf("spread_type", RandomSpreadType.LINEAR).forGetter(RandomSpreadStructurePlacement::spreadType)
                    )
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
    private final int spacing;
    private final int separation;
    private final RandomSpreadType spreadType;

    public RandomSpreadStructurePlacement(
        Vec3i vec3i,
        StructurePlacement.FrequencyReductionMethod frequencyReductionMethod,
        float f,
        int i,
        Optional<StructurePlacement.ExclusionZone> optional,
        int j,
        int k,
        RandomSpreadType randomSpreadType
    ) {
        super(vec3i, frequencyReductionMethod, f, i, optional);
        this.spacing = j;
        this.separation = k;
        this.spreadType = randomSpreadType;
    }

    public RandomSpreadStructurePlacement(int spacing, int separation, RandomSpreadType spreadType, int salt) {
        this(Vec3i.ZERO, StructurePlacement.FrequencyReductionMethod.DEFAULT, 1.0F, salt, Optional.empty(), spacing, separation, spreadType);
    }

    public int spacing() {
        return this.spacing;
    }

    public int separation() {
        return this.separation;
    }

    public RandomSpreadType spreadType() {
        return this.spreadType;
    }

    public ChunkPos getPotentialStructureChunk(long l, int i, int j) {
        int k = Math.floorDiv(i, this.spacing);
        int m = Math.floorDiv(j, this.spacing);
        WorldgenRandom worldgenRandom = new WorldgenRandom(new LegacyRandomSource(0L));
        worldgenRandom.setLargeFeatureWithSalt(l, k, m, this.salt());
        int n = this.spacing - this.separation;
        int o = this.spreadType.evaluate(worldgenRandom, n);
        int p = this.spreadType.evaluate(worldgenRandom, n);
        return new ChunkPos(k * this.spacing + o, m * this.spacing + p);
    }

    @Override
    protected boolean isPlacementChunk(ChunkGenerator generator, RandomState randomState, long seed, int x, int y) {
        ChunkPos chunkPos = this.getPotentialStructureChunk(seed, x, y);
        return chunkPos.x == x && chunkPos.z == y;
    }

    @Override
    public StructurePlacementType<?> type() {
        return StructurePlacementType.RANDOM_SPREAD;
    }
}

