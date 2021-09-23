package net.minecraft.world.gen.feature;

import com.mojang.serialization.Codec;
import java.util.List;
import net.minecraft.class_6622;
import net.minecraft.class_6626;
import net.minecraft.structure.MarginedStructureStart;
import net.minecraft.structure.StrongholdGenerator;
import net.minecraft.structure.StructurePiece;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.HeightLimitView;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.random.ChunkRandom;

public class StrongholdFeature extends MarginedStructureStart<DefaultFeatureConfig> {
    public StrongholdFeature(Codec<DefaultFeatureConfig> codec) {
        super(codec, StrongholdFeature::method_38686);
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
        return chunkGenerator.isStrongholdStartingChunk(chunkPos);
    }

    private static void method_38686(class_6626 structurePiecesHolder, DefaultFeatureConfig defaultFeatureConfig, class_6622.class_6623 record) {
        int i = 0;

        StrongholdGenerator.Start start;
        do {
            structurePiecesHolder.method_38719();
            record.random().setCarverSeed(record.seed() + i++, record.chunkPos().x, record.chunkPos().z);
            StrongholdGenerator.init();
            start = new StrongholdGenerator.Start(record.random(), record.chunkPos().getOffsetX(2), record.chunkPos().getOffsetZ(2));
            structurePiecesHolder.addPiece(start);
            start.fillOpenings(start, structurePiecesHolder, record.random());
            List<StructurePiece> list = start.pieces;

            while (!list.isEmpty()) {
                int j = record.random().nextInt(list.size());
                StructurePiece structurePiece = list.remove(j);
                structurePiece.fillOpenings(start, structurePiecesHolder, record.random());
            }

            structurePiecesHolder.method_38716(record.chunkGenerator().getSeaLevel(), record.chunkGenerator().getMinimumY(), record.random(), 10);
        } while (structurePiecesHolder.method_38720() || start.portalRoom == null);
    }
}

