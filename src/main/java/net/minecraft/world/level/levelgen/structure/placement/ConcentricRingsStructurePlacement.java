package net.minecraft.world.level.levelgen.structure.placement;

import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGenerator;

public record ConcentricRingsStructurePlacement(int distance, int spread, int count) implements StructurePlacement {
    public static final Codec<ConcentricRingsStructurePlacement> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Codec.intRange(0, 1023).fieldOf("distance").forGetter(ConcentricRingsStructurePlacement::distance), Codec.intRange(0, 1023).fieldOf("spread").forGetter(ConcentricRingsStructurePlacement::spread), Codec.intRange(1, 4095).fieldOf("count").forGetter(ConcentricRingsStructurePlacement::count)).apply(instance, (Function3)(ConcentricRingsStructurePlacement::new));
    });

    public ConcentricRingsStructurePlacement(int i, int j, int k) {
        this.distance = i;
        this.spread = j;
        this.count = k;
    }

    public boolean isFeatureChunk(ChunkGenerator chunkGenerator, long l, int i, int j) {
        List<ChunkPos> list = chunkGenerator.getRingPositionsFor(this);
        return list == null ? false : list.contains(new ChunkPos(i, j));
    }

    public StructurePlacementType<?> type() {
        return StructurePlacementType.CONCENTRIC_RINGS;
    }

    public int distance() {
        return this.distance;
    }

    public int spread() {
        return this.spread;
    }

    public int count() {
        return this.count;
    }
}

