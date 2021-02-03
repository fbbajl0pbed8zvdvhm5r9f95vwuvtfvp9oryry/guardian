package net.minecraft.world.gen.feature;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.class_5821;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.decorator.DecoratorContext;
import org.apache.commons.lang3.mutable.MutableBoolean;

public class DecoratedFeature extends Feature<DecoratedFeatureConfig> {
    public DecoratedFeature(Codec<DecoratedFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean generate(class_5821<DecoratedFeatureConfig> lvt1) {
        MutableBoolean mutableBoolean = new MutableBoolean();
        StructureWorldAccess structureWorldAccess = lvt1.method_33652();
        DecoratedFeatureConfig decoratedFeatureConfig = lvt1.method_33656();
        ChunkGenerator chunkGenerator = lvt1.method_33653();
        Random random = lvt1.method_33654();
        BlockPos blockPos = lvt1.method_33655();
        ConfiguredFeature<?, ?> configuredFeature = decoratedFeatureConfig.feature.get();
        decoratedFeatureConfig.decorator.getPositions(new DecoratorContext(structureWorldAccess, chunkGenerator), random, blockPos).forEach(blockPosx -> {
            if (configuredFeature.generate(structureWorldAccess, chunkGenerator, random, blockPosx)) {
                mutableBoolean.setTrue();
            }
        });
        return mutableBoolean.isTrue();
    }

    @Override
    public String toString() {
        return String.format("< %s [%s] >", this.getClass().getSimpleName(), Registry.FEATURE.getId(this));
    }
}

