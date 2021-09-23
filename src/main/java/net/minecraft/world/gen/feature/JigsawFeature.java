package net.minecraft.world.gen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.structure.MarginedStructureStart;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.pool.StructurePoolBasedGenerator;
import net.minecraft.structure.pool.StructurePools;
import net.minecraft.util.math.BlockPos;

public class JigsawFeature extends MarginedStructureStart<StructurePoolFeatureConfig> {
    public JigsawFeature(Codec<StructurePoolFeatureConfig> codec, int structureStartY, boolean modifyBoundingBox, boolean surface) {
        super(
            codec,
            (structurePiecesHolder, structurePoolFeatureConfig, record) -> {
                BlockPos blockPos = new BlockPos(record.chunkPos().getStartX(), structureStartY, record.chunkPos().getStartZ());
                StructurePools.initDefaultPools();
                StructurePoolBasedGenerator.generate(
                    record.registryAccess(),
                    structurePoolFeatureConfig,
                    PoolStructurePiece::new,
                    record.chunkGenerator(),
                    record.structureManager(),
                    blockPos,
                    structurePiecesHolder,
                    record.random(),
                    modifyBoundingBox,
                    surface,
                    record.heightAccessor(),
                    record.validBiome()
                );
            }
        );
    }
}

