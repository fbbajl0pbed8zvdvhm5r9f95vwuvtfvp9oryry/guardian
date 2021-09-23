package net.minecraft.world.gen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.class_6622;
import net.minecraft.class_6626;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.structure.MarginedStructureStart;
import net.minecraft.structure.NetherFossilGenerator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.EmptyBlockView;
import net.minecraft.world.biome.source.BiomeCoords;
import net.minecraft.world.gen.HeightContext;
import net.minecraft.world.gen.chunk.VerticalBlockSample;
import net.minecraft.world.gen.decorator.RangeDecoratorConfig;

public class NetherFossilFeature extends MarginedStructureStart<RangeDecoratorConfig> {
    public NetherFossilFeature(Codec<RangeDecoratorConfig> codec) {
        super(codec, NetherFossilFeature::method_38699);
    }

    private static void method_38699(class_6626 structurePiecesHolder, RangeDecoratorConfig rangeDecoratorConfig, class_6622.class_6623 record) {
        int i = record.chunkPos().getStartX() + record.random().nextInt(16);
        int j = record.chunkPos().getStartZ() + record.random().nextInt(16);
        int k = record.chunkGenerator().getSeaLevel();
        HeightContext heightContext = new HeightContext(record.chunkGenerator(), record.heightAccessor());
        int l = rangeDecoratorConfig.heightProvider.get(record.random(), heightContext);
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

        if (l > k) {
            if (record.validBiome()
                .test(record.chunkGenerator().getBiomeForNoiseGen(BiomeCoords.fromBlock(i), BiomeCoords.fromBlock(l), BiomeCoords.fromBlock(j)))) {
                NetherFossilGenerator.addPieces(record.structureManager(), structurePiecesHolder, record.random(), new BlockPos(i, l, j));
            }
        }
    }
}

