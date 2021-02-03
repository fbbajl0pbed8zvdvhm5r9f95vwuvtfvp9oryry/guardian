package net.minecraft.world.gen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.class_5821;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.StructureWorldAccess;

public class EmeraldOreFeature extends Feature<EmeraldOreFeatureConfig> {
    public EmeraldOreFeature(Codec<EmeraldOreFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean generate(class_5821<EmeraldOreFeatureConfig> lvt1) {
        StructureWorldAccess structureWorldAccess = lvt1.method_33652();
        BlockPos blockPos = lvt1.method_33655();
        EmeraldOreFeatureConfig emeraldOreFeatureConfig = lvt1.method_33656();
        if (structureWorldAccess.getBlockState(blockPos).isOf(emeraldOreFeatureConfig.target.getBlock())) {
            structureWorldAccess.setBlockState(blockPos, emeraldOreFeatureConfig.state, 2);
        }

        return true;
    }
}

