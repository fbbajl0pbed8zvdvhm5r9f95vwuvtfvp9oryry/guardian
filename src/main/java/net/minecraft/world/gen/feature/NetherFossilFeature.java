package net.minecraft.world.gen.feature;

import com.mojang.serialization.Codec;
import java.util.Optional;
import net.minecraft.class_6834;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.structure.NetherFossilGenerator;
import net.minecraft.structure.StructurePiecesGenerator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.EmptyBlockView;
import net.minecraft.world.biome.source.BiomeCoords;
import net.minecraft.world.gen.HeightContext;
import net.minecraft.world.gen.chunk.VerticalBlockSample;
import net.minecraft.world.gen.decorator.RangeDecoratorConfig;
import net.minecraft.world.gen.random.AtomicSimpleRandom;
import net.minecraft.world.gen.random.ChunkRandom;

public class NetherFossilFeature extends MarginedStructureFeature<RangeDecoratorConfig> {
    public NetherFossilFeature(Codec<RangeDecoratorConfig> configCodec) {
        super(configCodec, NetherFossilFeature::addPieces);
    }

    private static Optional<StructurePiecesGenerator<RangeDecoratorConfig>> addPieces(class_6834.class_6835<RangeDecoratorConfig> record) {
        ChunkRandom chunkRandom = new ChunkRandom(new AtomicSimpleRandom(0L));
        chunkRandom.setCarverSeed(record.seed(), record.chunkPos().x, record.chunkPos().z);
        int i = record.chunkPos().getStartX() + chunkRandom.nextInt(16);
        int j = record.chunkPos().getStartZ() + chunkRandom.nextInt(16);
        int k = record.chunkGenerator().getSeaLevel();
        HeightContext heightContext = new HeightContext(record.chunkGenerator(), record.heightAccessor());
        int l = record.config().heightProvider.get(chunkRandom, heightContext);
        VerticalBlockSample verticalBlockSample = record.chunkGenerator().getColumnSample(i, j, record.heightAccessor());
        BlockPos.Mutable mutable = new BlockPos.Mutable(i, l, j);

        while (l > k) {
            BlockState blockState = verticalBlockSample.getState(l);
            BlockState blockState2 = verticalBlockSample.getState(--l);
            if (blockState.isAir()
                && (blockState2.isOf(Blocks.SOUL_SAND) || blockState2.isSideSolidFullSquare(EmptyBlockView.INSTANCE, mutable.setY(l), Direction.UP))) {
                break;
            }
        }

        if (l <= k) {
            return Optional.empty();
        }

        if (!record.validBiome()
            .test(record.chunkGenerator().getBiomeForNoiseGen(BiomeCoords.fromBlock(i), BiomeCoords.fromBlock(l), BiomeCoords.fromBlock(j)))) {
            return Optional.empty();
        }

        BlockPos blockPos = new BlockPos(i, l, j);
        return Optional.of(
            (structurePiecesCollector, context) -> NetherFossilGenerator.addPieces(record.structureManager(), structurePiecesCollector, chunkRandom, blockPos)
        );
    }
}

