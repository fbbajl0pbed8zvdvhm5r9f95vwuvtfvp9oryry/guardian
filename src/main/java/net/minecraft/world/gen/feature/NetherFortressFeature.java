package net.minecraft.world.gen.feature;

import com.mojang.serialization.Codec;
import java.util.List;
import net.minecraft.class_6622;
import net.minecraft.class_6626;
import net.minecraft.entity.EntityType;
import net.minecraft.structure.NetherFortressGenerator;
import net.minecraft.structure.StructurePiece;
import net.minecraft.util.collection.Pool;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.HeightLimitView;
import net.minecraft.world.biome.SpawnSettings;
import net.minecraft.world.biome.source.BiomeCoords;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.random.ChunkRandom;

public class NetherFortressFeature extends StructureFeature<DefaultFeatureConfig> {
    public static final Pool<SpawnSettings.SpawnEntry> MONSTER_SPAWNS = Pool.of(
        new SpawnSettings.SpawnEntry(EntityType.BLAZE, 10, 2, 3),
        new SpawnSettings.SpawnEntry(EntityType.ZOMBIFIED_PIGLIN, 5, 4, 4),
        new SpawnSettings.SpawnEntry(EntityType.WITHER_SKELETON, 8, 5, 5),
        new SpawnSettings.SpawnEntry(EntityType.SKELETON, 2, 5, 5),
        new SpawnSettings.SpawnEntry(EntityType.MAGMA_CUBE, 3, 4, 4)
    );

    public NetherFortressFeature(Codec<DefaultFeatureConfig> codec) {
        super(codec, NetherFortressFeature::method_38679);
    }

    protected boolean shouldStartAt(
        ChunkGenerator chunkGenerator,
        BiomeSource biomeSource,
        long l,
        ChunkRandom chunkRandom,
        ChunkPos chunkPos,
        ChunkPos chunkPos2,
        DefaultFeatureConfig defaultFeatureConfig,
        HeightLimitView heightLimitView
    ) {
        return chunkRandom.nextInt(5) < 2;
    }

    private static void method_38679(class_6626 structurePiecesHolder, DefaultFeatureConfig defaultFeatureConfig, class_6622.class_6623 record) {
        if (record.validBiome()
            .test(
                record.chunkGenerator()
                    .getBiomeForNoiseGen(
                        BiomeCoords.fromBlock(record.chunkPos().getCenterX()), BiomeCoords.fromBlock(64), BiomeCoords.fromBlock(record.chunkPos().getCenterZ())
                    )
            )) {
            NetherFortressGenerator.Start start = new NetherFortressGenerator.Start(
                record.random(), record.chunkPos().getOffsetX(2), record.chunkPos().getOffsetZ(2)
            );
            structurePiecesHolder.addPiece(start);
            start.fillOpenings(start, structurePiecesHolder, record.random());
            List<StructurePiece> list = start.pieces;

            while (!list.isEmpty()) {
                int i = record.random().nextInt(list.size());
                StructurePiece structurePiece = list.remove(i);
                structurePiece.fillOpenings(start, structurePiecesHolder, record.random());
            }

            structurePiecesHolder.method_38718(record.random(), 48, 70);
        }
    }
}

